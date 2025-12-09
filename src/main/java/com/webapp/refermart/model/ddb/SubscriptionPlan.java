package com.webapp.refermart.model.ddb;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class SubscriptionPlan {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String planId ;

    private String planName;
    private Long validityInMonths;
    private Double costInINR;
    private Double costInUSD;
    private Double oldCostInINR;
    private Double oldCostInUSD;

    private Long monthlyReferrals;
    private Long monthlyBoosts;
    private Long monthlyMarketplaceQuota;

    private Boolean resumeInsights;
    private Boolean isActive;
}
