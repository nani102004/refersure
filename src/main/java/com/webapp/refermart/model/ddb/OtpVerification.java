package com.webapp.refermart.model.ddb;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class OtpVerification {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String id;

    private String otp;

    private Long expirationTimestamp;

    private String verificationType;

    private Boolean verified;

}
