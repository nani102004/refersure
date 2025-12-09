package com.webapp.refermart.tableMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApplicationMetadata {
    public static final String tableName = "Application";
    public static final String applicationDynamoDBTableQualifier = "ApplicationDynamoDBTable";
    public static final String applicationReferenceIdIndexName = "applicationReferenceId-index";
    public static final String candidateIdIndexName = "candidateId-index";
    public static final String referrerIdIndexName = "referrerId-timestamp-index";
    
}
