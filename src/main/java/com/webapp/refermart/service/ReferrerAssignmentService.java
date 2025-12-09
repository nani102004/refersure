package com.webapp.refermart.service;

import com.webapp.refermart.dao.ApplicationDAO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.DynamoDBOperationException;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.NoEligibleReferrerException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.Status;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.Application;
import com.webapp.refermart.model.ddb.Notification;
import com.webapp.refermart.model.ddb.UserProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

import static com.webapp.refermart.template.NotificationTemplate.REFERRER_CANDIDATE_ASSIGNED;

@Slf4j
@Service
public class ReferrerAssignmentService {

    private final ApplicationDAO applicationDAO;
    private final UserProfileDAO userProfileDAO;
    private final RoutingEventBridgeService eventBridgeService;
    private final RoutingSQSService sqsService;
    private final NotificationService notificationService;
    private final UserProfileService userProfileService;

    public ReferrerAssignmentService(ApplicationDAO applicationDAO, UserProfileDAO userProfileDAO, RoutingEventBridgeService eventBridgeService, RoutingSQSService sqsService, NotificationService notificationService, UserProfileService userProfileService) {
        this.applicationDAO = applicationDAO;
        this.userProfileDAO = userProfileDAO;
        this.eventBridgeService = eventBridgeService;
        this.sqsService = sqsService;
        this.notificationService = notificationService;
        this.userProfileService = userProfileService;
    }

    public String findNewReferrer(String applicationId, boolean shouldFilterOldReferrers) {
        return assignNewReferrer(applicationId, shouldFilterOldReferrers);
    }

    public String assignNewReferrer(String applicationId, boolean shouldFilterOldReferrers) {
            try {
                Application application = fetchApplication(applicationId);
                List<UserProfile> referrers = getReferrers(application.getCompanyId());
                referrers = filterReferrers(referrers, application, shouldFilterOldReferrers);

                if (referrers == null || referrers.isEmpty()) {
                    handleNoReferrerFound(application);
                    return null;
                }


                UserProfile selectedReferrer = selectRandomReferrer(referrers);
                handleReferrerFound(application, selectedReferrer.getUserId());
                return selectedReferrer.getUserId();
            } catch (DynamoDBOperationException e) {
                throw new ServiceException(
                    String.format("Database error while assigning referrer for application %s", applicationId),
                    "Unable to process referrer assignment at this time");
            }
        }

    private Application fetchApplication(String applicationId) {
        return applicationDAO.fetch(applicationId)
            .orElseThrow(() -> new InvalidInputException(
                String.format("Application not found with ID: %s", applicationId),
                "Invalid application ID provided"));
    }

    public String findNewReferrerByCompany(String companyId, boolean shouldFilterOldReferrers) {
        List<UserProfile> referrers = getReferrers(companyId);
        referrers = filterReferrers(referrers, null, shouldFilterOldReferrers);
        UserProfile selectedReferrer = selectRandomReferrer(referrers);
        return selectedReferrer.getUserId();
    }

    private List<UserProfile> getReferrers(String companyId) {
        List<UserProfile> referrers = userProfileDAO.getUsersByCompanyId(companyId);
        // if (referrers.isEmpty()) {
        //     // throw new NoEligibleReferrerException(
        //     //     String.format("No referrers found for company: %s", companyId),
        //     //     "No referrers available for this company");
        //     return null;
        // }
        return referrers;
    }

    private void handleReferrerFound(Application application, String referrerId) {
        try {
            UserProfile referrer = userProfileDAO.getUserProfile(referrerId)
            .orElseThrow(() -> new InvalidInputException("Referrer not found"));

            updateApplicationWithNewReferrer(application, referrer);

            eventBridgeService.scheduleReferrerSLACheck(application.getApplicationId());

            UserProfile candidate = userProfileService.getUserProfileOrException(application.getCandidateId());

            notificationService.create(
                Notification.builder()
                    .userId(referrer.getUserId())
                    .type(REFERRER_CANDIDATE_ASSIGNED.getType())
                    .title(REFERRER_CANDIDATE_ASSIGNED.getTitle())
                    .message(String.format(REFERRER_CANDIDATE_ASSIGNED.getMessage(), candidate.getName()))
                    .redirectUrl(REFERRER_CANDIDATE_ASSIGNED.getRedirectUrl())
                    .build()
            );
        } catch (Exception e) {
            log.error("Failed to process referrer assignment", e);
            throw new ServiceException("Failed to assign referrer");
        }
    }

    private void handleNoReferrerFound(Application application) {
        if (application.getRetryCount() + 1 >= Application.MAX_RETRY_LIMIT) {
            sqsService.pushToDLQ(application.getApplicationId());
            updateApplicationStatus(application, Status.RETRIES_EXCEEDED);
            return;
        }

        // Create new application with increased retry count
        Application newApplication = Application.builder()
            .applicationId(application.getApplicationId())
            .applicationReferenceId(application.getApplicationReferenceId())
            .status(Status.MATCHING)
            .candidateId(application.getCandidateId())
            .companyId(application.getCompanyId())
            .jobLink(application.getJobLink())
            .resumeId(application.getResumeId())
            .writeUp(application.getWriteUp())
            .referrerId(application.getReferrerId())
            .retryCount(application.getRetryCount() + 1)
            .createdTimestamp(System.currentTimeMillis())
            .build();

        applicationDAO.create(newApplication);
        sqsService.pushToPendingQueue(newApplication.getApplicationId());
    }

    private List<UserProfile> filterReferrers(List<UserProfile> referrers, Application application, boolean shouldFilterOldReferrers) {
        referrers = referrers.stream()
            .filter(this::isEligibleReferrer)
            .collect(Collectors.toList());

        if (shouldFilterOldReferrers) {
            referrers = filterInactiveReferrers(referrers, application.getApplicationReferenceId());
        }

        referrers = filterByWeeklyLimits(referrers);

        if (referrers.isEmpty()) {
            // throw new NoEligibleReferrerException(
            //     String.format("No eligible referrers found for application: %s", application.getApplicationId()),
            //     "No available referrers match the criteria");
            return null;
        }

        return referrers;
    }

    private void updateApplicationWithNewReferrer(Application application, UserProfile referrer) {
        Application updatedApplication = Application.builder()
            .applicationId(application.getApplicationId())
            .applicationReferenceId(application.getApplicationReferenceId())
            .candidateId(application.getCandidateId())
            .companyId(application.getCompanyId())
            .jobLink(application.getJobLink())
            .resumeId(application.getResumeId())
            .writeUp(application.getWriteUp())
            .referrerId(referrer.getUserId())
            .status(Status.ASSIGNED)
            .createdTimestamp(System.currentTimeMillis())
            .build();

        try {
            applicationDAO.update(updatedApplication);
        } catch (DynamoDBOperationException e) {
            throw new ServiceException(
                String.format("Failed to update application %s with new referrer %s", 
                    application.getApplicationId(), referrer.getUserId()),
                "Unable to complete referrer assignment");
        }
    }

    private boolean isEligibleReferrer(UserProfile profile) {
        return profile.getUserRoles().contains(UserRole.REFERRER) &&
               profile.getWorkEmailVerified();
    }

    private List<UserProfile> filterInactiveReferrers(List<UserProfile> referrers, String applicationReferenceId) {
    List<Application> applications;
    try {
        applications = applicationDAO.getApplicationsByApplicationReferenceId(applicationReferenceId);
    } catch (DynamoDBOperationException e) {
        throw new ServiceException("Failed to fetch applications for filtering inactive referrers");
    }


    //TODO: instead of assigned status, there will be SLA_BREACHED status (or UNAVAILABLE status)
    Set<String> inactiveReferrerIds = applications.stream()
        .filter(app -> app.getStatus() == Status.ASSIGNED)
        .map(Application::getReferrerId)
        .collect(Collectors.toSet()); 

    return referrers.stream()
        .filter(referrer -> !inactiveReferrerIds.contains(referrer.getUserId()))
        .collect(Collectors.toList());
}

private void updateApplicationStatus(Application application, Status newStatus) {
        try {
            Application updatedApplication = Application.builder()
                .applicationId(application.getApplicationId())
                .applicationReferenceId(application.getApplicationReferenceId())
                .candidateId(application.getCandidateId())
                .companyId(application.getCompanyId())
                .jobLink(application.getJobLink())
                .resumeId(application.getResumeId())
                .writeUp(application.getWriteUp())
                .referrerId(application.getReferrerId())
                .status(newStatus)
                .retryCount(application.getRetryCount())
                .build();

            applicationDAO.update(updatedApplication);
            log.info("Updated application {} status to {}", application.getApplicationId(), newStatus);
        } catch (Exception e) {
            log.error("Failed to update application status", e);
            throw new ServiceException("Failed to update application status");
        }
    }

    private List<UserProfile> filterByWeeklyLimits(List<UserProfile> referrers) {
    try {
        long weekStartTimestamp = getCurrentWeekStartTimestamp();
        
        Map<String, Long> weeklyReferralCounts = new HashMap<>();
        for (UserProfile referrer : referrers) {
            try {
                List<Application> weeklyApplications = applicationDAO.getApplicationsSinceTimestamp(
                    referrer.getUserId(),
                    weekStartTimestamp
                );
                weeklyReferralCounts.put(referrer.getUserId(), (long) weeklyApplications.size());
            } catch (DynamoDBOperationException e) {
                weeklyReferralCounts.put(referrer.getUserId(), Long.MAX_VALUE);
            }
        }

        return referrers.stream()
            .filter(referrer -> {
                int maxRequests = referrer.getMaxRequestsPerWeek() != null ? 
                    referrer.getMaxRequestsPerWeek() : 5;
                return weeklyReferralCounts.getOrDefault(referrer.getUserId(), 0L) < maxRequests;
            })
            .collect(Collectors.toList());
    } catch (Exception e) {
        throw new ServiceException("Failed to filter referrers by weekly limits");
    }
}

    private UserProfile selectRandomReferrer(List<UserProfile> referrers) {
        int randomIndex = new Random().nextInt(referrers.size());
        return referrers.get(randomIndex);
    }

    private long getCurrentWeekStartTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                                       .withHour(0)
                                       .withMinute(0)
                                       .withSecond(0)
                                       .withNano(0);
        return startOfWeek.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}