package com.webapp.refermart.model.ddb;

import com.webapp.refermart.tableMetadata.FeatureFlagMetadata;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class FeatureFlag {

    @Getter(onMethod_ = @__({@DynamoDbPartitionKey, @DynamoDbAttribute(FeatureFlagMetadata.FEATURE_NAME_ATTRIBUTE)}))
    private String featureName;

    @Getter(onMethod_ = @__({@DynamoDbSortKey, @DynamoDbAttribute(FeatureFlagMetadata.USER_SCOPE_ATTRIBUTE)}))
    private String userScope;

    @Getter(onMethod_ = @__({@DynamoDbAttribute(FeatureFlagMetadata.FEATURE_VALUE_ATTRIBUTE)}))
    private Boolean featureValue;

}
