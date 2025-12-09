package com.webapp.refermart.dao;

import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import com.webapp.refermart.model.ddb.OtpVerification;
import com.webapp.refermart.tableMetadata.OtpVerificationMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.Optional;

import static com.webapp.refermart.constant.BeanConstants.DYNAMO_DB_EXCEPTION_RESOLVER;

@Service
public class OtpVerificationDAO {

    private final DynamoDbTable<OtpVerification> otpTable;
    private final ExceptionResolver exceptionResolver;

    @Autowired
    public OtpVerificationDAO(
            @Qualifier(OtpVerificationMetadata.otpVerificationDynamoDBTableQualifier) final DynamoDbTable<OtpVerification> otpTable,
            @Qualifier(DYNAMO_DB_EXCEPTION_RESOLVER) final ExceptionResolver exceptionResolver) {
        this.otpTable = otpTable;
        this.exceptionResolver = exceptionResolver;
    }

    public void createOtp(final OtpVerification otp) {
        try {
            otpTable.putItem(PutItemEnhancedRequest.builder(OtpVerification.class).item(otp).build());
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to store OTP for id: %s", otp.getId()), e);
        }
    }

    public Optional<OtpVerification> getOtp(final String id) {
        try {
            return Optional.ofNullable(otpTable.getItem(getOtpKey(id)));
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to retrieve OTP for id: %s", id), e);
        }
    }

    public void deleteOtp(final String id) {
        try {
            otpTable.deleteItem(getOtpKey(id));
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to delete OTP for id: %s", id), e);
        }
    }

    private static Key getOtpKey(final String id) {
        return Key.builder().partitionValue(id).build();
    }
}
