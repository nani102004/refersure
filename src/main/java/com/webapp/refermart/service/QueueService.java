package com.webapp.refermart.service;

import com.webapp.refermart.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.Collections;
import java.util.Map;

@Service
public class QueueService {
    final SqsClient sqsClient;

    @Autowired
    public QueueService(final SqsClient sqsClient) {
        this.sqsClient = sqsClient;
    }

    /**
     * Sends a message to the specified SQS queue without any message attributes.
     */
    public void sendMessage(String queueName, String message) {
        sendMessage(queueName, message, Collections.emptyMap());
    }

    /**
     * Sends a message to the specified SQS queue with message attributes.
     *
     * @param queueName           the name of the SQS queue
     * @param message             the message body to send
     * @param messageAttributeMap message attributes to attach
     * @throws ServiceException if unable to send the message to the queue
     */
    public void sendMessage(String queueName, String message, Map<String, MessageAttributeValue> messageAttributeMap) {
        try {
            CreateQueueRequest request = CreateQueueRequest.builder()
                .queueName(queueName)
                .build();

            sqsClient.createQueue(request);

            GetQueueUrlRequest getQueueRequest = GetQueueUrlRequest.builder()
                .queueName(queueName)
                .build();

            String queueUrl = sqsClient.getQueueUrl(getQueueRequest).queueUrl();
            SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(message)
                .messageAttributes(messageAttributeMap)
                .build();

            sqsClient.sendMessage(sendMsgRequest);
        } catch (SqsException e) {
            throw new ServiceException("Unable to send message to queue", e, "Queue error: " + e.awsErrorDetails().errorMessage());
        }
    }
}
