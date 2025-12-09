package com.webapp.refermart.service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.util.Value;
import com.webapp.refermart.constant.AWSConstants;
import com.webapp.refermart.exception.ServiceException;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.scheduler.model.CreateScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.Target;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindow;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindowMode;

@Slf4j
@Service
public class RoutingEventBridgeService {
    private final SchedulerClient schedulerClient;
    private final ObjectMapper objectMapper;

    @Value("${app.referralVerification.cloudEvent.arn}")
    String lambdaArn;

    @Value("${app.referralVerification.cloudEvent.roleArn}")
    String roleArn;

    private static final DateTimeFormatter AWS_AT_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            .withZone(ZoneOffset.UTC);

    public RoutingEventBridgeService() {
        this.schedulerClient = SchedulerClient.builder()
            .region(AWSConstants.AWS_REGION)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    public void scheduleReferrerSLACheck(String applicationId) {
        try {
            Instant triggerTime = Instant.now().plusSeconds(60L * 60 * 24 * AWSConstants.EventBridgeConstants.SLA_CHECK_DELAY_DAYS);
            String formattedTime = AWS_AT_FORMATTER.format(triggerTime);

            String scheduleName = "sla-check-" + applicationId + "-" + triggerTime.getEpochSecond();
            // can take the constants from application.properties
            String groupName = AWSConstants.EventBridgeConstants.GROUP_NAME;

            String jsonPayload = createEventDetail(applicationId);

            CreateScheduleRequest scheduleRequest = CreateScheduleRequest.builder()
                .name(scheduleName)
                .groupName(groupName)
                .scheduleExpression("at(" + formattedTime + ")")
                .flexibleTimeWindow(FlexibleTimeWindow.builder()
                    .mode(FlexibleTimeWindowMode.OFF)
                    .build())
                .target(Target.builder()
                    .arn(lambdaArn)
                    .roleArn(roleArn)
                    .input(jsonPayload)
                    .build())
                .build();

            schedulerClient.createSchedule(scheduleRequest);
            log.info("Scheduled SLA check for application: {} at {}", applicationId, formattedTime);
        } catch (Exception e) {
            log.error("Failed to schedule SLA check for application: {}", applicationId, e);
            throw new ServiceException("Failed to schedule SLA check: " + e.getMessage());
        }
    }

    private String createEventDetail(String applicationId) throws JsonProcessingException {
        Map<String, String> detail = new HashMap<>();
        detail.put("applicationId", applicationId);
        detail.put("triggerStatus", AWSConstants.TriggerTypes.SLA_BREACHED);
        return objectMapper.writeValueAsString(detail);
    }
}