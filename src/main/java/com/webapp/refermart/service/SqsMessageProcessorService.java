package com.webapp.refermart.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webapp.refermart.controller.request.application.RoutingRequest;
import com.webapp.refermart.model.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

@Service
@Slf4j
public class SqsMessageProcessorService {

    private final RoutingService routingService;
    private final SqsClient sqsClient;
    private final String QUEUE_URL ;
    private static final ObjectMapper objectMapper=new ObjectMapper();

    @Autowired
    public SqsMessageProcessorService(RoutingService routingService,SqsClient sqsClient, @Value("${app.sqsURL}") String sqsURL) {
        this.routingService = routingService;
        this.sqsClient = sqsClient;
        this.QUEUE_URL = sqsURL;
    }

    public void fetchAndProcessAllMessages() {
        int totalProcessed = 0;
        int totalDeleted = 0;

        while (true) {
            ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                    .queueUrl(QUEUE_URL)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(1)
                    .visibilityTimeout(7200)
                    .build();

            List<Message> messages = sqsClient.receiveMessage(request).messages();

            if (messages.isEmpty()) {
                log.info("Queue is empty. Processed {} messages, Deleted {} successfully.", totalProcessed, totalDeleted);
                break;
            }

            for (Message message : messages) {
                totalProcessed++;
                try {
                    JsonNode jsonNode = objectMapper.readTree(message.body());
                    String applicationId = jsonNode.get("applicationId").asText();
                    String triggerStatus = jsonNode.get("triggerStatus").asText();
                    RoutingRequest routingRequest=new RoutingRequest();
                    routingRequest.setApplicationId(applicationId);
                    routingRequest.setStatus(Status.valueOf(triggerStatus));
                    routingService.handleRoutingRequest(routingRequest)  ;
                    deleteMessage(message);
                    totalDeleted++;
                    log.info("Processed and deleted message: {}", message.messageId());
                } catch (Exception e) {
                    log.error("Error while processing message: {}", message.messageId(), e);
                }
            }
        }
    }


    private void deleteMessage(Message message) {
        DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                .queueUrl(QUEUE_URL)
                .receiptHandle(message.receiptHandle())
                .build();
        sqsClient.deleteMessage(deleteRequest);
    }
}
