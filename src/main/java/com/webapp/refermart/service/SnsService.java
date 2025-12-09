package com.webapp.refermart.service;

import com.webapp.refermart.constant.AWSConstants;
import com.webapp.refermart.constant.OtpConstants;
import com.webapp.refermart.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import software.amazon.awssdk.services.sns.model.SnsException;

@Service
@Slf4j
public class SnsService {
    private final SnsClient snsClient;
    private final ParameterStoreService parameterStoreService;

    @Autowired
    public SnsService(ParameterStoreService parameterStoreService) {
        this.parameterStoreService = parameterStoreService;
        this.snsClient = SnsClient.builder()
            .region(AWSConstants.AWS_REGION)
            .credentialsProvider(DefaultCredentialsProvider.create())
            .build();
    }

    public void sendOTP(String phoneNumber, String otp) {
        try {
            Map<String, MessageAttributeValue> smsAttributes = new HashMap<>();
        smsAttributes.put("AWS.SNS.SMS.SMSType", MessageAttributeValue.builder()
                .dataType("String")
                .stringValue("Transactional")
                .build());

        PublishRequest request = PublishRequest.builder()
                .phoneNumber(phoneNumber)
                .message(String.format(OtpConstants.SMS_OTP_MESSAGE, otp))
                .messageAttributes(smsAttributes)
                .build();
                
            PublishResponse response = snsClient.publish(request);
        } catch (SnsException e) {
            throw new ServiceException("Failed to send SMS", e);
        }
    }
}