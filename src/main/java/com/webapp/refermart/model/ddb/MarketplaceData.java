package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.MarketplaceStatus;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class MarketplaceData {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String marketplaceListingId;
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = "userId-index")}))
    private String userId;
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = "companyId-index")}))
    private String companyId ;
    private MarketplaceStatus status ;
    private String referrerId ;
}
