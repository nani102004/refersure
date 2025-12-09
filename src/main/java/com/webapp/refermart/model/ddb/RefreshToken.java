package com.webapp.refermart.model.ddb;

import com.webapp.refermart.tableMetadata.RefreshTokenMetadata;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class RefreshToken {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String token;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = RefreshTokenMetadata.userIdIndexName)}))
    private String userId;

    private Long createdTimestamp;

    private Boolean isValid;

}

