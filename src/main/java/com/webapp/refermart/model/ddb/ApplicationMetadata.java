package com.webapp.refermart.model.ddb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ApplicationMetadata {
    private String companyId;
    private String jobLink;
    private String writeUp;
    private boolean premiumUser;
    private Instant createdAt;
}
