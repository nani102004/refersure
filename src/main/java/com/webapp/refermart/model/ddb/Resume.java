package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.ddb.converter.MapToStringConverter;
import com.webapp.refermart.tableMetadata.ResumeMetadata;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Resume {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String resumeId;

    private String resumeFileKey;

    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = ResumeMetadata.userIdIndexName)}))
    private String userId;

    @Getter(onMethod_ = @__({@DynamoDbConvertedBy(MapToStringConverter.class)}))
    private Map<String, Object> parsedData;

    private List<String> resumeFeedback;

    @Getter(onMethod = @__({@DynamoDbSecondarySortKey(indexNames = ResumeMetadata.userIdentificationKeyIndexName)}))
    private Long createdAt;
    @Getter(onMethod = @__({@DynamoDbSecondaryPartitionKey(indexNames = ResumeMetadata.userIdentificationKeyIndexName)}))
    private String userIdentificationKey;

    private Integer resumeScore;
}
