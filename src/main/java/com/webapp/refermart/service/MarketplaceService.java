package com.webapp.refermart.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.CreateMarketplaceRequest;
import com.webapp.refermart.controller.request.marketplace.ApplicationFromMarketplaceRequest;
import com.webapp.refermart.controller.request.marketplace.ApplicationMarketplaceUpdateRequest;
import com.webapp.refermart.controller.response.MarketplaceListing;
import com.webapp.refermart.controller.response.ReferrerApplication;
import com.webapp.refermart.dao.MarketplaceDataDao;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.MarketplaceStatus;
import com.webapp.refermart.model.Status;
import com.webapp.refermart.model.ddb.Application;
import com.webapp.refermart.model.ddb.MarketplaceData;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.util.DateTimeUtil;
import com.webapp.refermart.util.LLMUtil;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.scheduler.model.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MarketplaceService {

    private final UserProfileService userProfileService;
    private final SchedulerClient schedulerClient;
    private final String groupName;
    private final String arn;
    private final String roleArn;
    private final static ObjectMapper objectMapper = new ObjectMapper();
    private final MarketplaceDataDao marketplaceDataDao;
    private final ResumeService resumeService;
    private final ApplicationService applicationService;

    @Autowired
    public MarketplaceService(MarketplaceDataDao marketplaceDataDao,
                              UserProfileService userProfileService,
                              SchedulerClient schedulerClient,
                              @Value("${app.marketplace.cloudEvent.groupName}") String groupName,
                              @Value("${app.marketplace.cloudEvent.arn}") String arn,
                              @Value("${app.marketplace.cloudEvent.roleArn}") String roleArn,
                              ResumeService resumeService,
                              ApplicationService applicationService) {
        this.marketplaceDataDao = marketplaceDataDao;
        this.userProfileService = userProfileService;
        this.schedulerClient = schedulerClient;
        this.groupName = groupName;
        this.arn = arn;
        this.roleArn = roleArn;
        this.resumeService = resumeService;
        this.applicationService = applicationService;
    }

    public MarketplaceData getMarketplaceDataOrException(@NonNull final String marketplaceListingId) {
        return marketplaceDataDao.fetch(marketplaceListingId).orElseThrow(() ->
            new InvalidInputException("No marketplace data found for - " + marketplaceListingId, "Marketplace data not found"));
    }

    private void scheduleEvent(String scheduleName, Instant triggerTime, String payload) {
        String formattedTime = DateTimeUtil.AWS_AT_FORMATTER.format(triggerTime);
        CreateScheduleRequest createScheduleRequest = CreateScheduleRequest.builder()
            .name(scheduleName)
            .groupName(groupName)
            .scheduleExpression("at(" + formattedTime + ")")
            .flexibleTimeWindow(FlexibleTimeWindow.builder()
                .mode(FlexibleTimeWindowMode.OFF)
                .build())
            .target(Target.builder()
                .arn(arn)
                .roleArn(roleArn)
                .input(payload)
                .build())
            .build();

        try {
            schedulerClient.createSchedule(createScheduleRequest);
        } catch (ConflictException e) {
            UpdateScheduleRequest updateScheduleRequest = UpdateScheduleRequest.builder()
                .name(scheduleName)
                .groupName(groupName)
                .scheduleExpression("at(" + formattedTime + ")")
                .flexibleTimeWindow(FlexibleTimeWindow.builder()
                    .mode(FlexibleTimeWindowMode.OFF)
                    .build())
                .target(Target.builder()
                    .arn(arn)
                    .roleArn(roleArn)
                    .input(payload)
                    .build())
                .build();

            schedulerClient.updateSchedule(updateScheduleRequest);
        }
    }
    public void createMarketplace(CreateMarketplaceRequest createMarketplaceRequest, String userId) {
        UserProfile candidate=userProfileService.getUserProfileOrException(userId) ;
        if(candidate.getMarketplaceQuota() < createMarketplaceRequest.getCompanyIdList().size()){
            throw new ServiceException("Marketplace quota exceeded");
        }
        Set<String> existingCompanyIds = marketplaceDataDao.getAllFromIndex("userId", "userId-index")
                .stream()
                .map(MarketplaceData::getCompanyId)
                .collect(Collectors.toSet());

        createMarketplaceRequest.getCompanyIdList().stream()
                .filter(existingCompanyIds::contains)
                .findFirst()
                .ifPresent(duplicateId -> {
                    throw new ServiceException("User already applied for company: " + duplicateId);
                });

        List<MarketplaceData> newEntries = createMarketplaceRequest.getCompanyIdList().stream()
                .map(companyId -> MarketplaceData.builder()
                        .marketplaceListingId(UUID.randomUUID().toString())
                        .userId(candidate.getUserId())
                        .companyId(companyId)
                        .status(MarketplaceStatus.MKT_MATCHING)
                        .referrerId(null)
                        .build()
                )
                .collect(Collectors.toList());

        marketplaceDataDao.updateItems(newEntries);

        candidate.setMarketplaceQuota(candidate.getMarketplaceQuota() - newEntries.size());
        userProfileService.updateUserProfile(candidate);

        for(MarketplaceData marketplaceData : newEntries){
            try{
                scheduleMarketplaceExpiryEvent(marketplaceData.getMarketplaceListingId());
            } catch (Exception e) {
                /*To Do
                 *Add marketplaceListingId for which event could not be created in DLQ
                 */
            }
        }
    }

    public void scheduleMarketplaceExpiryEvent(String marketplaceId) throws JsonProcessingException {
        String scheduleName = "marketplace-expiry-" + marketplaceId;
        Instant triggerTime = Instant.now().plus(15, ChronoUnit.DAYS);
        String payload = objectMapper.writeValueAsString(Map.of(
                "eventType", "MARKETPLACE_EXPIRY",
                "marketplaceRequestId", marketplaceId
        ));
        scheduleEvent(scheduleName, triggerTime, payload);
    }

    public void scheduleMarketplaceAssignedExpiryEvent(String marketplaceId, String applicationId) {
        String scheduleName = "marketplace-assigned-expiry-" + marketplaceId;
        Instant triggerTime = Instant.now().plus(1, ChronoUnit.DAYS) ;
        String payload;
        try {
            payload = objectMapper.writeValueAsString(Map.of(
                "eventType", "MARKETPLACE_ASSIGNED_EXPIRY",
                "marketplaceListingId", marketplaceId,
                "applicationId", applicationId
            ));
        } catch (JsonProcessingException e) {
            throw new ServiceException(e.getMessage(), e);
        }
        scheduleEvent(scheduleName, triggerTime, payload);
    }

    public List<MarketplaceListing> getMarketplaceListings() {
        String userId = UserContextProvider.getUserIdOrException();
        UserProfile userProfile = userProfileService.getUserProfileOrException(userId);

        if (userProfile.getCompanyId() == null) {
            throw new IllegalStateException("Recruiter does not belong to any company");
        }

        List<MarketplaceData> marketplaceDataList = marketplaceDataDao.getByCompanyIdIncludingStatuses(userProfile.getCompanyId(), List.of(MarketplaceStatus.MKT_MATCHING));

        Set<String> candidateIds = marketplaceDataList.stream()
            .map(MarketplaceData::getUserId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        List<UserProfile> candidatesProfiles = userProfileService.getUserProfilesExceptHighRisk(new ArrayList<>(candidateIds));

        Set<String> resumeIds = candidatesProfiles.stream()
            .map(UserProfile::getResumeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        List<Resume> resumes = resumeService.getResumes(new ArrayList<>(resumeIds));

        Map<String, UserProfile> candidateProfileMap = candidatesProfiles.stream()
            .collect(Collectors.toMap(UserProfile::getUserId, Function.identity()));

        Map<String, Resume> resumeMap = resumes.stream()
            .collect(Collectors.toMap(Resume::getResumeId, Function.identity()));

        ObjectMapper mapper = new ObjectMapper();

        return marketplaceDataList.stream()
            .filter(marketplaceData -> candidateProfileMap.containsKey(marketplaceData.getUserId()))
            .map(marketplaceData -> {
                UserProfile profile = candidateProfileMap.get(marketplaceData.getUserId());
                Resume resume = resumeMap.get(profile.getResumeId());
                String resumeId = null;
                Integer resumeScore = profile.getResumeScore();
                List<String> companies = new ArrayList<>();
                List<String> institutes = new ArrayList<>();
                List<String> skills = new ArrayList<>();
                double totalYearsOfExperience = 0.0;

                if (resume != null) {
                    Map<String, Object> parsedResume = resume.getParsedData();
                    if (parsedResume != null) {
                        companies = LLMUtil.extractStringList(parsedResume.get("companies"));
                        institutes = LLMUtil.extractStringList(parsedResume.get("institutes"));
                        skills = LLMUtil.extractStringList(parsedResume.get("skills"));
                        List<ReferrerApplication.Experience> experience = mapper.convertValue(parsedResume.get("experience"), new TypeReference<>() {
                        });

                        int totalMonths = experience.stream()
                            .mapToInt(e -> e.total_months_worked() != null ? e.total_months_worked() : 0)
                            .sum();

                        totalYearsOfExperience = totalMonths / 12.0;
                    }
                    resumeId = resume.getResumeId();
                }

                return MarketplaceListing.builder()
                    .marketplaceListingId(marketplaceData.getMarketplaceListingId())
                    .companyId(marketplaceData.getCompanyId())
                    .status(marketplaceData.getStatus())
                    .resumeId(resumeId)
                    .resumeScore(resumeScore)
                    .writeUp(profile.getWriteUp())
                    .name(profile.getName())
                    .emailId(profile.getEmailId())
                    .phoneNumber(profile.getPhoneNumber())
                    .discipline(profile.getDiscipline())
                    .linkedInUrl(profile.getLinkedInUrl())
                    .companies(companies)
                    .institutes(institutes)
                    .totalYearsOfExperience(totalYearsOfExperience)
                    .skills(skills)
                    .build();
            })
            .collect(Collectors.toList());
    }

    public void createApplicationFromMarketplace(ApplicationFromMarketplaceRequest applicationFromMarketplaceRequest) {
        MarketplaceData marketplaceData = getMarketplaceDataOrException(applicationFromMarketplaceRequest.getMarketplaceListingId());
        String refererId = UserContextProvider.getUserIdOrException();

        Application application = applicationService.createApplication(marketplaceData, refererId);

        marketplaceData.setReferrerId(refererId);
        marketplaceData.setStatus(MarketplaceStatus.MKT_ACCEPTED);
        marketplaceDataDao.update(marketplaceData);

        scheduleMarketplaceAssignedExpiryEvent(marketplaceData.getMarketplaceListingId(), application.getApplicationId());
    }

    public void updateApplicationAndMarketplace(ApplicationMarketplaceUpdateRequest applicationMarketplaceUpdateRequest) {
        MarketplaceData marketplaceData = getMarketplaceDataOrException(applicationMarketplaceUpdateRequest.getMarketplaceListingId());
        Application application = applicationService.getApplicationOrException(applicationMarketplaceUpdateRequest.getApplicationId());
        if (Status.ASSIGNED == application.getStatus()) {
            application.setStatus(Status.SLA_BREACHED);
            applicationService.update(application);
            marketplaceData.setStatus(MarketplaceStatus.MKT_MATCHING);
            marketplaceData.setReferrerId("");
            marketplaceDataDao.update(marketplaceData);
        }
    }

    public void updateMarketPlaceListing(String marketplaceId) {
        MarketplaceData marketplaceData = getMarketplaceDataOrException(marketplaceId);
        if (marketplaceData.getStatus() == MarketplaceStatus.MKT_MATCHING) {
            marketplaceData.setStatus(MarketplaceStatus.MKT_EXPIRED);
            marketplaceDataDao.update(marketplaceData);
        }
    }
    public List<String> getRegistrationsByUserId(String userId) {
        return marketplaceDataDao.getMarketplaceListingsByUser(userId).stream()
            .map(MarketplaceData::getCompanyId)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
}
