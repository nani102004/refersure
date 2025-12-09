package com.webapp.refermart.service;

import org.springframework.stereotype.Service;

import com.webapp.refermart.constant.AWSConstants;
import com.webapp.refermart.exception.ServiceException;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SqsException;

@Slf4j
@Service
public class RoutingSQSService {
    private final SqsClient sqsClient;

    public RoutingSQSService() {
        this.sqsClient = SqsClient.builder()
            .region(AWSConstants.AWS_REGION)
            .build();
    }

    public void pushToPendingQueue(String applicationId) {
        SendMessageRequest request = SendMessageRequest.builder()
            .queueUrl(AWSConstants.SQSConstants.PENDING_QUEUE_URL)
            .messageBody(applicationId)
            .build();
        
        try {
            sqsClient.sendMessage(request);
            log.info("Pushed application {} to pending queue", applicationId);
        } catch (SqsException e) {
            log.error("Failed to push application {} to queue", applicationId, e);
            throw new ServiceException("Failed to queue application");
        }
    }

    public void pushToDLQ(String applicationId) {
        SendMessageRequest request = SendMessageRequest.builder()
            .queueUrl(AWSConstants.SQSConstants.DLQ_URL)
            .messageBody(applicationId)
            .build();
        
        try {
            sqsClient.sendMessage(request);
            log.info("Pushed application {} to DLQ", applicationId);
        } catch (SqsException e) {
            log.error("Failed to push application {} to DLQ", applicationId, e);
            throw new ServiceException("Failed to process DLQ");
        }
    }
}
