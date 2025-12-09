package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.UserRole;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ReferralToken {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String token;

    @Getter(onMethod = @__({
            @DynamoDbSecondaryPartitionKey(indexNames = "referrerId-index"),
    }))
    private String referrerId;

    private UserRole role;

    private String email;

    private Long createdAt;

    private Boolean redeemed;

    private Long redeemedAt;

    private Long offerValidTill;
}

