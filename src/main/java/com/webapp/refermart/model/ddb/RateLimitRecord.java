package com.webapp.refermart.model.ddb;


import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class RateLimitRecord {
    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String rateLimitKey;
    private Long expiresIn;
    private Integer requestCount;
}
