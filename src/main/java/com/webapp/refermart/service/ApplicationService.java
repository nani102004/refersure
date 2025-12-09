package com.webapp.refermart.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.oauth2.sdk.util.StringUtils;
import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.ReferralRequest;
import com.webapp.refermart.controller.response.CandidateApplicationResponse;
import com.webapp.refermart.controller.response.ReferrerApplication;
import com.webapp.refermart.dao.ApplicationDAO;
import com.webapp.refermart.dao.MarketplaceDataDao;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.NoEligibleReferrerException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.exception.UnauthorizedAccessException;
import com.webapp.refermart.model.MarketplaceStatus;
import com.webapp.refermart.model.RiskLevel;
import com.webapp.refermart.model.Status;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.*;
import com.webapp.refermart.util.LLMUtil;
import com.webapp.refermart.util.URLUtils;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.webapp.refermart.template.EmailTemplate.REFERRAL_EMAIL_TEMPLATE;
import static com.webapp.refermart.template.NotificationTemplate.CANDIDATE_REFERRED;

@Slf4j
@Service
public class ApplicationService {
    private static final Map<Status, UserRole> STATUS_ROLE_MAP = Map.ofEntries(
        Map.entry(Status.COMPLETED, UserRole.REFERRER),
        Map.entry(Status.UNFIT, UserRole.REFERRER),
        Map.entry(Status.JOB_EXPIRED, UserRole.REFERRER),
        Map.entry(Status.MATCHING, UserRole.INTERNAL),
        Map.entry(Status.ASSIGNED, UserRole.INTERNAL),
        Map.entry(Status.RETRIES_EXCEEDED, UserRole.INTERNAL),
        Map.entry(Status.SLA_BREACHED, UserRole.INTERNAL),
        Map.entry(Status.WITHDRAWN, UserRole.CANDIDATE),
        Map.entry(Status.REFERRER_UNAVAILABLE, UserRole.INTERNAL)
    );

    private static final List<Status> REFERRER_EXCLUDED_STATUS_LIST = List.of(Status.SLA_BREACHED);
    private final ApplicationDAO applicationDAO;
    private final ReferrerService referrerService;
    private final UserProfileService userProfileService;
    private final ReferrerAssignmentService referrerAssignmentService;
    private final AppConfig appConfig;
    private final EmailService emailService;
    private final CompanyDetailsService companyDetailsService;
    private final ResumeService resumeService;
    private final MarketplaceDataDao marketplaceDataDao;
    private final UpsertInvestigationService upsertInvestigationService;
    private final NotificationService notificationService;

    @Autowired
    public ApplicationService(final ApplicationDAO applicationDAO, final ReferrerService referrerService, final UserProfileService userProfileService, AppConfig appConfig, EmailService emailService, CompanyDetailsService companyDetailsService, ResumeService resumeService, ReferrerAssignmentService referrerAssignmentService, MarketplaceDataDao marketplaceDataDao, UpsertInvestigationService upsertInvestigationService, NotificationService notificationService) {
        this.applicationDAO = applicationDAO;
        this.referrerService = referrerService;
        this.userProfileService = userProfileService;
        this.appConfig = appConfig;
        this.emailService = emailService;
        this.companyDetailsService = companyDetailsService;
        this.resumeService = resumeService;
        this.referrerAssignmentService = referrerAssignmentService;
        this.marketplaceDataDao = marketplaceDataDao;
        this.upsertInvestigationService = upsertInvestigationService;
        this.notificationService = notificationService;
    }

    private String generateNewApplicationId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public void createApplication(final ReferralRequest referralRequest) {
        createApplication(referralRequest, true);
    }

    public void createApplication(final ReferralRequest referralRequest, boolean checkQuota) {
        String normalizedUrl = URLUtils.normalizeUrl(referralRequest.getJobLink());
        String jobId = URLUtils.generateUrlHash(normalizedUrl);
        String applicationReferenceId = referralRequest.getCandidateId() + "_" + referralRequest.getCompanyId() + "_" + jobId;

        List<Application> applications = applicationDAO.getApplicationsByApplicationReferenceId(applicationReferenceId);
        if (!applications.isEmpty() && !referralRequest.isPremiumUser()) {
            throw new ServiceException("DuplicateApplicationException: Candidate already applied to this job.", "Application already exists for this candidate and job. Upgrade to premium version for more referral requests");
        }

        UserProfile candidate = userProfileService.getUserProfileOrException(referralRequest.getCandidateId());

        if (checkQuota) {
            Long quota = candidate.getReferralQuota();
            if (quota == null || quota == 0L) {
                throw new ServiceException(
                    "Candidate has no remaining referral quota.",
                    "You have used all your application credits."
                );
            }
            candidate.setReferralQuota(quota - 1);
        }

        if (RiskLevel.HIGH.equals(candidate.getRiskLevel()) && !candidate.getUserRiskVerified()) {
            upsertInvestigationService.upsertInvestigationRequest(candidate.getUserId(), referralRequest);

            if (checkQuota) userProfileService.updateUserProfile(candidate);

            throw new ServiceException(
                "HighRiskVerificationPending",
                "Your profile is under review and you cannot apply for referrals until verification is complete."
            );
        }

        String resumeId = candidate.getResumeId();
        if (StringUtils.isNotBlank(referralRequest.getResumeFileKey())) {
            Resume resume = resumeService.create(referralRequest.getCandidateId(), referralRequest.getResumeFileKey());
            resumeId = resume.getResumeId();
            candidate.setResumeId(resumeId);
        }
        if (StringUtils.isNotBlank(referralRequest.getWriteUp())) {
            candidate.setWriteUp(referralRequest.getWriteUp());
        }
        userProfileService.updateUserProfile(candidate);

        String referrerId = referrerService.getReferrerId(referralRequest.getCompanyId());

        Application application = Application.builder()
            .applicationId(generateNewApplicationId())
            .applicationReferenceId(applicationReferenceId)
            .companyId(referralRequest.getCompanyId())
            .candidateId(referralRequest.getCandidateId())
            .referrerId(referrerId)
            .jobLink(normalizedUrl)
            .writeUp(referralRequest.getWriteUp())
            .source("SYSTEM")
            .status(Status.MATCHING)
            .createdTimestamp(System.currentTimeMillis())
            .resumeId(resumeId)
            .build();

        applicationDAO.create(application);
    }


    public Application createApplication(MarketplaceData marketplaceData, String refererId) {
        UserProfile candidate = userProfileService.getUserProfileOrException(marketplaceData.getUserId());

        String applicationId = generateNewApplicationId();

        String applicationReferenceId = candidate.getUserId() + "_" + marketplaceData.getCompanyId() + "_" + marketplaceData.getMarketplaceListingId();

        Application application = Application.builder()
            .applicationId(applicationId)
            .applicationReferenceId(applicationReferenceId)
            .companyId(marketplaceData.getCompanyId())
            .candidateId(candidate.getUserId())
            .referrerId(refererId)
            .writeUp(candidate.getWriteUp())
            .status(Status.ASSIGNED)
            .source("MARKETPLACE_" + marketplaceData.getCompanyId())
            .resumeId(candidate.getResumeId())
            .createdTimestamp(System.currentTimeMillis())
            .build();

        applicationDAO.create(application);

        return application;
    }

    public List<ReferrerApplication> getReferrerApplications(String referrerId) {
        List<Application> applications = applicationDAO.getByReferrerIdExcludingStatuses(referrerId, REFERRER_EXCLUDED_STATUS_LIST);

        Set<String> candidateIds = applications.stream()
            .map(Application::getCandidateId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Set<String> resumeIds = applications.stream()
            .map(Application::getResumeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        List<UserProfile> candidatesProfiles = userProfileService.getUserProfiles(new ArrayList<>(candidateIds));

        Map<String, UserProfile> candidateProfileMap = candidatesProfiles.stream()
            .collect(Collectors.toMap(UserProfile::getUserId, Function.identity()));

        List<Resume> resumes = resumeService.getResumes(new ArrayList<>(resumeIds));

        Map<String, Resume> resumeMap = resumes.stream()
            .collect(Collectors.toMap(Resume::getResumeId, Function.identity()));

        ObjectMapper mapper = new ObjectMapper();


        return applications.stream()
            .filter(app -> candidateProfileMap.containsKey(app.getCandidateId()))
            .map(app -> {
                UserProfile profile = candidateProfileMap.get(app.getCandidateId());
                Integer resumeScore = profile.getResumeScore();
                Resume resume = resumeMap.get(app.getResumeId());
                List<String> companies = new ArrayList<>();
                List<String> institutes = new ArrayList<>();
                List<String> skills = new ArrayList<>();
                List<String> socials = new ArrayList<>();
                List<ReferrerApplication.Education> education = new ArrayList<>();
                List<ReferrerApplication.Experience> experience = new ArrayList<>();
                List<ReferrerApplication.Project> projects = new ArrayList<>();
                double totalYearsOfExperience = 0.0;
                String resumeUrl = null;

                if (resume != null) {
                    Map<String, Object> parsedResume = resume.getParsedData();
                    if (parsedResume != null) {
                        companies = LLMUtil.extractStringList(parsedResume.get("companies"));
                        institutes = LLMUtil.extractStringList(parsedResume.get("institutes"));
                        skills = LLMUtil.extractStringList(parsedResume.get("skills"));
                        socials = LLMUtil.extractStringList(parsedResume.get("socials"));
                        education = mapper.convertValue(parsedResume.get("education"), new TypeReference<>() {
                        });
                        experience = mapper.convertValue(parsedResume.get("experience"), new TypeReference<>() {
                        });
                        projects = mapper.convertValue(parsedResume.get("projects"), new TypeReference<>() {
                        });

                        int totalMonths = experience.stream()
                            .mapToInt(e -> e.total_months_worked() != null ? e.total_months_worked() : 0)
                            .sum();

                        totalYearsOfExperience = totalMonths / 12.0;
                    }
                    try {
                        resumeUrl = new URI(appConfig.getResumeS3URL())
                            .resolve(resume.getResumeFileKey())
                            .toString();
                    } catch (URISyntaxException ignored) {
                    }
                }

                return ReferrerApplication.builder()
                    .applicationId(app.getApplicationId())
                    .applicationReferenceId(app.getApplicationReferenceId())
                    .companyId(app.getCompanyId())
                    .status(app.getStatus())
                    .jobLink(app.getJobLink())
                    .resumeUrl(resumeUrl)
                    .writeUp(app.getWriteUp())
                    .name(profile.getName())
                    .emailId(profile.getEmailId())
                    .phoneNumber(profile.getPhoneNumber())
                    .discipline(profile.getDiscipline())
                    .linkedInUrl(profile.getLinkedInUrl())
                    .companies(companies)
                    .institutes(institutes)
                    .totalYearsOfExperience(totalYearsOfExperience)
                    .resumeScore(resumeScore)
                    .skills(skills)
                    .education(education)
                    .experience(experience)
                    .projects(projects)
                    .socials(socials)
                    .createdAt(app.getCreatedTimestamp())
                    .build();
            })
            .collect(Collectors.toList());
    }

    public List<CandidateApplicationResponse> getCandidateApplications(final String candidateId) {
        List<Application> applications = applicationDAO.getByCandidateId(candidateId);
        UserProfile profile = userProfileService.getUserProfileOrException(candidateId);

        return applications.stream()
            .map(app -> {
                CandidateApplicationResponse response = new CandidateApplicationResponse();
                response.setCandidateName(profile.getName());
                response.setJobLink(app.getJobLink());
                response.setStatus(app.getStatus());
                response.setLastUpdated(Instant.now()); // TODO: Replace with actual last updated timestamp when logic is developed in future
                response.setApplicationId(app.getApplicationId());
                response.setCompanyId(app.getCompanyId());
                return response;
            })
            .collect(Collectors.toList());
    }

    public void updateApplicationStatus(@NonNull final String applicationId, @NonNull final Status status) {
        final String userId = UserContextProvider.getUserIdOrException();
        validateUserCanSetStatusOrException(status, userId);
        final Application application = getApplicationOrException(applicationId);
        final String source = application.getSource();
        if (status == Status.COMPLETED) {
            final List<Application> applicationsList = applicationDAO.getApplicationsByApplicationReferenceId(application.getApplicationReferenceId());

            for (Application app : applicationsList) {
                if (application.getApplicationId().equals(app.getApplicationId())) {
                    app.setStatus(Status.COMPLETED);
                } else {
                    if(app.getStatus() == Status.ASSIGNED || app.getStatus() == Status.MATCHING) {
                        app.setStatus(Status.REQUEST_ALREADY_PROCESSED);
                    }
                }
            }

            applicationDAO.updateItems(applicationsList);

            if (source != null && source.startsWith("MARKETPLACE_")) {
                MarketplaceData marketplaceData = fetchMarketplaceDataByApplication(application);
                marketplaceData.setStatus(MarketplaceStatus.MKT_COMPLETED);
                marketplaceDataDao.update(marketplaceData);
            }

            UserProfile candidateProfile = userProfileService.getUserProfileOrException(application.getCandidateId());
            CompanyDetails companyDetails = companyDetailsService.getCompanyDetailsOrException(application.getCompanyId());
            sendReferralNotification(candidateProfile, companyDetails, application);
        } else if (status == Status.WITHDRAWN) {
            final List<Application> applicationsList = applicationDAO.getApplicationsByApplicationReferenceId(application.getApplicationReferenceId());
            applicationsList.forEach(app -> app.setStatus(Status.WITHDRAWN));
            applicationDAO.updateItems(applicationsList);
        } else {
            application.setStatus(status);
            if (source != null && source.startsWith("MARKETPLACE_")) {
                MarketplaceData marketplaceData = fetchMarketplaceDataByApplication(application);
                marketplaceData.setStatus(MarketplaceStatus.MKT_MATCHING);
                marketplaceData.setReferrerId("");
                marketplaceDataDao.update(marketplaceData);
            } else if(status == Status.UNFIT  || status == Status.SLA_BREACHED) {
                // TODO: trigger routing api
                try {
                    String newReferrerId = referrerAssignmentService.findNewReferrer(applicationId, true);
                    application.setReferrerId(newReferrerId);
                    application.setStatus(Status.ASSIGNED);
                    application.setCreatedTimestamp(System.currentTimeMillis());
                } catch (NoEligibleReferrerException e) {
                    application.setStatus(Status.REFERRER_UNAVAILABLE);
                }
            }
            applicationDAO.update(application);
            if (status == Status.UNFIT) {
                try {
                    String newReferrerId = referrerAssignmentService.findNewReferrer(applicationId, true);
                    application.setReferrerId(newReferrerId);
                    application.setStatus(Status.ASSIGNED);
                    application.setCreatedTimestamp(System.currentTimeMillis());
                    applicationDAO.update(application);
                } catch (NoEligibleReferrerException e) {
                    //TODO: return null here
                    application.setStatus(Status.REFERRER_UNAVAILABLE);
                    applicationDAO.update(application);
                }
                if (source != null && source.startsWith("MARKETPLACE_")) {
                    MarketplaceData marketplaceData = fetchMarketplaceDataByApplication(application);
                    marketplaceData.setStatus(MarketplaceStatus.MKT_MATCHING);
                    marketplaceData.setReferrerId("");
                    marketplaceDataDao.update(marketplaceData);
                } else {
                    // TODO: trigger routing api
                }
            }
            if (status == Status.SLA_BREACHED) {
                try {
                    String newReferrerId = referrerAssignmentService.findNewReferrer(applicationId, true);
                    application.setReferrerId(newReferrerId);
                    application.setStatus(Status.ASSIGNED);
                    application.setCreatedTimestamp(System.currentTimeMillis());
                    applicationDAO.update(application);
                } catch (NoEligibleReferrerException e) {
                    //TODO: return null here or
                    application.setStatus(Status.REFERRER_UNAVAILABLE);
                    applicationDAO.update(application);
                }
            }
        }
    }

    private void sendReferralNotification(UserProfile candidateProfile, CompanyDetails companyDetails, Application application) {
        notificationService.create(
            Notification.builder()
                .userId(candidateProfile.getUserId())
                .type(CANDIDATE_REFERRED.getType())
                .title(CANDIDATE_REFERRED.getTitle())
                .message(String.format(CANDIDATE_REFERRED.getMessage(), companyDetails.getName()))
                .build()
        );

        sendReferralEmail(candidateProfile.getEmailId(), candidateProfile.getName(), companyDetails.getName(), application.getJobLink());
    }

    public void update(Application application) {
        applicationDAO.update(application);
    }

    private MarketplaceData fetchMarketplaceDataByApplication(Application application) {
        return marketplaceDataDao.getByUserCompanyAndReferrerIdSingle(application.getCandidateId(), application.getCompanyId(), application.getReferrerId()).orElseThrow(
            () -> new InvalidInputException("No marketplace data found for application " + application.getApplicationId())
        );
    }

    public Application getApplicationOrException(@NonNull final String applicationId) {
        return applicationDAO.fetch(applicationId).orElseThrow(() ->
            new InvalidInputException("No application found for application - " + applicationId, "Application not found"));
    }

    private void sendReferralEmail(String emailId, String name, String companyName, String jobLink) {
        final String subject = REFERRAL_EMAIL_TEMPLATE.getSubject();
        final String bodyText = String.format(REFERRAL_EMAIL_TEMPLATE.getBodyText(), name, companyName, jobLink);
        final String bodyHtml = String.format(REFERRAL_EMAIL_TEMPLATE.getBodyHtml(), name, companyName, jobLink);

        emailService.sendEmail(emailId, appConfig.getSenderEmail(), subject, bodyText, bodyHtml, REFERRAL_EMAIL_TEMPLATE.getTags());
    }

    private void validateUserCanSetStatusOrException(final Status status, final String userId) {
        Set<UserRole> roles = userProfileService.getUserProfileOrException(userId).getUserRoles();
        UserRole requiredRole = STATUS_ROLE_MAP.get(status);

        if (requiredRole == null || !roles.contains(requiredRole)) {
            throw new UnauthorizedAccessException("User is not allowed to set status: " + status);
        }
    }
}
