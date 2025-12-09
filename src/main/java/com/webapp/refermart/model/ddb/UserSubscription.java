package com.webapp.refermart.model.ddb;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class UserSubscription {
    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String subscriptionId;
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = "userId-index")}))
    private String userId;
    private String planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private SubscriptionStatus status;
    public enum SubscriptionStatus {
        ACTIVE,
        EXPIRED
    }

    private Long remainingMonths;
    private Long referrals;
    private Long boosts;
    private Long marketplaceQuota;
}
