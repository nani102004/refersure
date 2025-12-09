package com.webapp.refermart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webapp.refermart.constant.SubscriptionConstants;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.response.UserSubscriptionDTO;
import com.webapp.refermart.dao.SubscriptionPlanDAO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.dao.UserSubscriptionDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.SubscriptionPlan;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.model.ddb.UserSubscription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.scheduler.model.CreateScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindow;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindowMode;
import software.amazon.awssdk.services.scheduler.model.Target;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
public class SubscriptionService {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter AWS_AT_FORMATTER = DateTimeFormatter
        .ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        .withZone(ZoneOffset.UTC);
    private final UserSubscriptionDAO userSubscriptionDAO;
    private final SubscriptionPlanDAO subscriptionPlanDAO;
    private final SchedulerClient schedulerClient;
    private final String groupName;
    private final String roleArn;
    private final String arn;
    private final UserProfileDAO userProfileDAO;

    @Autowired
    public SubscriptionService(UserSubscriptionDAO userSubscriptionDAO,
                               SubscriptionPlanDAO subscriptionPlanDAO,
                               SchedulerClient schedulerClient,
                               @Value("${app.subscription.cloudEvent.groupName}") String groupName,
                               @Value("${app.subscription.cloudEvent.roleArn}") String roleArn,
                               @Value("${app.subscription.cloudEvent.arn}") String arn,
                               UserProfileDAO userProfileDAO
    ) {
        this.userSubscriptionDAO = userSubscriptionDAO;
        this.subscriptionPlanDAO = subscriptionPlanDAO;
        this.schedulerClient = schedulerClient;
        this.groupName = groupName;
        this.roleArn = roleArn;
        this.arn = arn;
        this.userProfileDAO = userProfileDAO;
    }

    private void scheduleEvent(String scheduleName, Instant triggerTime, String payload) {
        String formattedTime = AWS_AT_FORMATTER.format(triggerTime);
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

        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                schedulerClient.createSchedule(createScheduleRequest);
                return;
            } catch (Exception e) {
                if (attempt == maxAttempts) {
                    throw new ServiceException("Failed to schedule event after retries", e);
                }
                try {
                    Thread.sleep(500L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new ServiceException("Retry interrupted while scheduling event", ie);
                }
            }
        }
    }

    private String createPayload(String eventType, String subscriptionId, String userId) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                "eventType", eventType,
                "subscriptionId", subscriptionId,
                "userId", userId
            ));
        } catch (Exception e) {
            throw new ServiceException("Error while serializing event to JSON", e);
        }
    }

    public UserProfile handleUserSignUp(UserProfile userProfile) {
        UserProfile updatedUserProfile = createFreePlanAndUpdateUser(userProfile);
        scheduleEvent(
            "freePlanRefresh" + Instant.now().toEpochMilli(),
            Instant.now().plus(30, ChronoUnit.DAYS),
            createPayload("PLAN_REFRESH", updatedUserProfile.getActiveSubscriptionId(), userProfile.getUserId())
        );
        return updatedUserProfile;
    }

    public void handlePlanPurchase(String planId, String userId) {
        SubscriptionPlan subscriptionPlan = subscriptionPlanDAO.fetch(planId)
            .orElseThrow(() -> new InvalidInputException("Invalid subscription plan"));
        UserProfile userProfile = userProfileDAO.getUserProfile(userId)
            .orElseThrow(() -> new InvalidInputException("Invalid user profile"));
        UserSubscription oldSubscription = userSubscriptionDAO.fetch(userProfile.getActiveSubscriptionId())
            .orElseThrow(() -> new InvalidInputException("Invalid subscription plan"));
        oldSubscription.setStatus(UserSubscription.SubscriptionStatus.EXPIRED);
        oldSubscription.setEndDate(LocalDate.now());
        userSubscriptionDAO.update(oldSubscription);

        UserSubscription userSubscription = UserSubscription
            .builder()
            .subscriptionId(UUID.randomUUID().toString())
            .planId(subscriptionPlan.getPlanId())
            .userId(userProfile.getUserId())
            .boosts(subscriptionPlan.getMonthlyBoosts())
            .referrals(subscriptionPlan.getMonthlyReferrals())
            .marketplaceQuota(subscriptionPlan.getMonthlyMarketplaceQuota())
            .startDate(LocalDate.now())
            .endDate(LocalDate.now().plusMonths(subscriptionPlan.getValidityInMonths()))
            .remainingMonths(subscriptionPlan.getValidityInMonths() - 1)
            .status(UserSubscription.SubscriptionStatus.ACTIVE)
            .build();
        userSubscriptionDAO.create(userSubscription);

        userProfile.setActiveSubscriptionId(userSubscription.getSubscriptionId());
        userProfile.setReferralQuota(userSubscription.getReferrals());
        userProfile.setBoostQuota(userSubscription.getBoosts());
        userProfile.setMarketplaceQuota(Math.toIntExact(userSubscription.getMarketplaceQuota()));

        userProfileDAO.updateUserProfile(userProfile);
        String payload = createPayload("PLAN_REFRESH", userSubscription.getSubscriptionId(), userProfile.getUserId());
        Instant now = Instant.now();
        Instant retryTriggerTime = now.plus(30, ChronoUnit.DAYS);
        scheduleEvent("PlanRefresh" + now.toEpochMilli(), retryTriggerTime, payload);
    }

    public void handlePlanRefresh(String subscriptionId, String userId) {
        UserSubscription subscription = userSubscriptionDAO.fetch(subscriptionId)
            .orElseThrow(() -> new InvalidInputException("Subscription not found"));

        if (subscription.getStatus() == UserSubscription.SubscriptionStatus.EXPIRED) {
            return;
        }

        UserProfile userProfile = userProfileDAO.getUserProfile(userId)
            .orElseThrow(() -> new InvalidInputException("Invalid user profile"));

        if (!subscriptionId.equals(userProfile.getActiveSubscriptionId())) {
            return;
        }

        if (SubscriptionConstants.freeTierPlanId.equals(subscription.getPlanId())) {
            userProfile.setReferralQuota(subscription.getReferrals());
            userProfile.setBoostQuota(subscription.getBoosts());
            userProfile.setMarketplaceQuota(Math.toIntExact(subscription.getMarketplaceQuota()));
            userProfileDAO.updateUserProfile(userProfile);

            scheduleEvent(
                "freePlanRefresh" + Instant.now().toEpochMilli(),
                Instant.now().plus(30, ChronoUnit.DAYS),
                createPayload("PLAN_REFRESH", subscriptionId, userId)
            );
            return;
        }

        if (subscription.getRemainingMonths() != null && subscription.getRemainingMonths() > 0) {
            subscription.setRemainingMonths(subscription.getRemainingMonths() - 1);
            userSubscriptionDAO.update(subscription);

            userProfile.setReferralQuota(subscription.getReferrals());
            userProfile.setBoostQuota(subscription.getBoosts());
            userProfile.setMarketplaceQuota(Math.toIntExact(subscription.getMarketplaceQuota()));
            userProfileDAO.updateUserProfile(userProfile);

            scheduleEvent(
                "PlanRefresh" + Instant.now().toEpochMilli(),
                Instant.now().plus(30, ChronoUnit.DAYS),
                createPayload("PLAN_REFRESH", subscriptionId, userId)
            );
            return;
        }

        subscription.setStatus(UserSubscription.SubscriptionStatus.EXPIRED);
        userSubscriptionDAO.update(subscription);

        UserProfile updatedUserProfile = createFreePlanAndUpdateUser(userProfile);
        scheduleEvent(
            "freePlanRefresh" + Instant.now().toEpochMilli(),
            Instant.now().plus(30, ChronoUnit.DAYS),
            createPayload("PLAN_REFRESH", updatedUserProfile.getActiveSubscriptionId(), userId)
        );
    }

    private UserProfile createFreePlanAndUpdateUser(UserProfile userProfile) {
        SubscriptionPlan subscriptionPlan = subscriptionPlanDAO.fetch(SubscriptionConstants.freeTierPlanId)
            .orElseThrow(() -> new InvalidInputException("Free tier plan not found"));

        UserSubscription userSubscription = UserSubscription.builder()
            .subscriptionId(UUID.randomUUID().toString())
            .planId(subscriptionPlan.getPlanId())
            .userId(userProfile.getUserId())
            .referrals(subscriptionPlan.getMonthlyReferrals())
            .boosts(subscriptionPlan.getMonthlyBoosts())
            .marketplaceQuota(subscriptionPlan.getMonthlyMarketplaceQuota())
            .startDate(LocalDate.now())
            .status(UserSubscription.SubscriptionStatus.ACTIVE)
            .build();
        userSubscriptionDAO.create(userSubscription);

        userProfile.setActiveSubscriptionId(userSubscription.getSubscriptionId());
        userProfile.setReferralQuota(userSubscription.getReferrals());
        userProfile.setBoostQuota(userSubscription.getBoosts());
        userProfile.setMarketplaceQuota(Math.toIntExact(userSubscription.getMarketplaceQuota()));
        return userProfileDAO.updateUserProfile(userProfile);
    }

    public List<SubscriptionPlan> getAllActivePlans() {
        return subscriptionPlanDAO.getAllItems()
            .stream()
            .filter(plan -> Boolean.TRUE.equals(plan.getIsActive()))
            .collect(Collectors.toList());
    }

    public SubscriptionPlan getSubscriptionPlan(String planId) {
        return subscriptionPlanDAO.fetch(planId).orElseThrow(() -> new InvalidInputException("Plan not found"));
    }

    public UserSubscriptionDTO getUserSubscription() {
        String userId = UserContextProvider.getUserIdOrException();
        return userSubscriptionDAO.fetchByUserId(userId).stream()
            .filter(sub -> sub.getStatus() == UserSubscription.SubscriptionStatus.ACTIVE)
            .findFirst()
            .flatMap(subscription -> subscriptionPlanDAO.fetch(subscription.getPlanId())
                .map(plan -> UserSubscriptionDTO.builder()
                    .userSubscription(subscription)
                    .subscriptionPlan(plan)
                    .build())
            )
            .orElse(UserSubscriptionDTO.builder().build());
    }
}
