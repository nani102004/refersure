package com.webapp.refermart.model.ddb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ReferralVerification {
    
    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String applicationId;
    
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = "referrerId-timestamp-index")}))
    private String referrerId;
    
    public enum VerificationStatus {
        PENDING_2FA,
        VERIFIED,
        DISPUTED
    }
    
    private VerificationStatus status;
    private Long creationTimestamp;
    private Integer retryCount;
}
