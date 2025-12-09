package com.webapp.refermart.tableMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FeatureFlagMetadata {
    public static final String TABLE_NAME = "FeatureFlag";
    public static final String FEATURE_FLAG_TABLE_QUALIFIER = "featureFlagDynamoDBTable";
    public static final String FEATURE_NAME_ATTRIBUTE = "FeatureName";
    public static final String USER_SCOPE_ATTRIBUTE = "UserScope";
    public static final String FEATURE_VALUE_ATTRIBUTE = "FeatureValue";
}
