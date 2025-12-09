package com.webapp.refermart.tableMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserProfileMetadata {

    public static final String tableName = "UserProfile";
    public static final String userProfileDynamoDBTableQualifier = "UserProfileDynamoDBTable";
    public static final String emailIdIndexName = "emailId-index";
    public static final String companyIdIndexName = "companyId-index";
    public static final String workEmailIdIndexName = "workEmailId-index";
    public static final String phoneNumberIndexName = "phoneNumber-index";
}
