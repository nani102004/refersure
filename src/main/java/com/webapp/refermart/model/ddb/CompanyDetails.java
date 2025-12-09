package com.webapp.refermart.model.ddb;

import com.webapp.refermart.model.FieldName;
import com.webapp.refermart.model.FieldRequirementType;
import com.webapp.refermart.model.SocialChannel;
import com.webapp.refermart.model.ddb.converter.MapEnumToEnumConverter;
import com.webapp.refermart.model.ddb.converter.MapEnumToStringConverter;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class CompanyDetails {

    @Getter(onMethod = @__({@DynamoDbPartitionKey}))
    private String companyId;

    private String name;

    private String logoUrl;

    private String careerPageUrl;

    // @Getter(onMethod_ = @__({@DynamoDbConvertedBy(value = SocialChannelConverter.class)}))
    // private Map<SocialChannel, String> socialLinks;

    @Getter(onMethod_ = @__({@DynamoDbConvertedBy(value = FieldNameConverter.class)}))
    private Map<FieldName, FieldRequirementType> fieldConfiguration;

    private String emailDomain;

    private Integer numEmployees;

    private String description;

    private java.util.List<String> benefits;

    private String industryType;

    private String size;

    /**
     * DDB enhanced client converters
     */
    // public static class SocialChannelConverter extends MapEnumToStringConverter<SocialChannel> {
    //     public SocialChannelConverter() {
    //         super(SocialChannel.class);
    //     }
    // }

    public static class FieldNameConverter extends MapEnumToEnumConverter<FieldName, FieldRequirementType> {
        public FieldNameConverter() {
            super(FieldName.class, FieldRequirementType.class);
        }
    }

}


