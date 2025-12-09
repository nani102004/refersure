package com.webapp.refermart.model.ddb;

import com.neovisionaries.i18n.CountryCode;
import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.model.RiskLevel;
import com.webapp.refermart.model.UserRole;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbVersionAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.webapp.refermart.tableMetadata.UserProfileMetadata.*;


@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class UserProfile {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String userId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = emailIdIndexName)}))
    private String emailId;

    private String name;

    private Discipline discipline;

    private CountryCode countryCode;

    private Set<UserRole> userRoles;

    /**
     * Verification P1,
     * Recruiter - Optional
     * Candidate - Mandatory
     */
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = phoneNumberIndexName)}))
    private String phoneNumber;

    @Getter(onMethod = @__({@DynamoDbVersionAttribute}))
    private Integer version;

    /**
     * Referrer specific fields
     */
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = companyIdIndexName)}))
    private String companyId;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = workEmailIdIndexName)}))
    private String workEmailId;

    @Builder.Default
    private Boolean workEmailVerified=false ;

    @Builder.Default
    private Integer maxRequestsPerWeek = 5;

    /**
     * Candidate specific fields
     */
    private String linkedInUrl;

    private String resumeId;

    private Integer marketplaceQuota;

    private String writeUp;

    private Instant lastLoginAt;

    @Builder.Default
    private Double creditScore = 0.0;

    @Builder.Default
    private Integer disputeCount = 0;

    @Builder.Default
    private Long successfulReferrals=0L;

    private String activeSubscriptionId;
    private Long referralQuota;
    private Long boostQuota;

    @Builder.Default
    private Map<String, String> oauthAttributes = new HashMap<>();

    private RiskLevel riskLevel;

    @Builder.Default
    private Boolean userRiskVerified = false;

    private Integer resumeScore;

    @Builder.Default
    private Boolean isDuplicateAccount=false;
}