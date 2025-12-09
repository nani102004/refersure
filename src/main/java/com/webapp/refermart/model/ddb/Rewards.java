package com.webapp.refermart.model.ddb;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Rewards {
    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String orderId ;
    private String rewardId ;
    private String referrerId ;
    private Double amount ;
    private String timestamp ;
    /* TO DO
     * status is set as 'ORDER_PLACED' for all rewards.
     * Functionality to update the status of reward to be incorporated later.
     */
    private String status ;
}
