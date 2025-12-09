package com.webapp.refermart.dao;

import com.webapp.refermart.exception.DynamoDBOperationException;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.Status;
import com.webapp.refermart.model.ddb.Application;
import com.webapp.refermart.tableMetadata.ApplicationMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

@Service
public class ApplicationDAO extends AbstractDBDAO<Application> {

    @Autowired
    public ApplicationDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(Application.class));
    }

    public List<Application> getByCandidateId(final String candidateId) {
        return this.getAllFromIndex(candidateId, ApplicationMetadata.candidateIdIndexName);
    }

    public List<Application> getByReferrerId(final String referrerId) {
        return this.getAllFromIndex(referrerId, ApplicationMetadata.referrerIdIndexName);
    }

    public List<Application> getApplicationsByApplicationReferenceId(final String applicationReferenceId) {
        QueryConditional queryConditional = QueryConditional.keyEqualTo(
        Key.builder().partitionValue(applicationReferenceId).build()
    );
        return dbStore.queryByIndex(
            ApplicationMetadata.applicationReferenceIdIndexName,
            queryConditional,
            null
        );
    }

    /**
     * Retrieves a list of Application objects for a given referrerId, excluding applications
     * whose status is in the provided excludedStatuses list.
     * <p>
     * Builds a DynamoDB filter expression that excludes each of the specified statuses using
     * multiple inequality conditions combined with AND.
     *
     * @param referrerId       The referrer ID to query applications for.
     * @param excludedStatuses List of Status enums to exclude from the results.
     * @return List of Application objects matching the referrerId and not having any excluded status.
     */
    public List<Application> getByReferrerIdExcludingStatuses(String referrerId, List<Status> excludedStatuses) {
        Map<String, String> expressionNames = new HashMap<>();
        expressionNames.put("#status", "status");

        Map<String, AttributeValue> expressionValues = new HashMap<>();
        StringJoiner filterConditions = new StringJoiner(" AND ");

        for (int i = 0; i < excludedStatuses.size(); i++) {
            String placeholder = ":status" + i;
            filterConditions.add("#status <> " + placeholder);
            expressionValues.put(placeholder, AttributeValue.builder().s(excludedStatuses.get(i).name()).build());
        }

        String filterExpressionStr = filterConditions.toString();

        Expression filterExpression = Expression.builder()
            .expression(filterExpressionStr)
            .expressionNames(expressionNames)
            .expressionValues(expressionValues)
            .build();

        QueryConditional queryConditional = QueryConditional.keyEqualTo(Key.builder().partitionValue(referrerId).build());

        return dbStore.queryByIndex(ApplicationMetadata.referrerIdIndexName, queryConditional, filterExpression);
    }

    public List<Application> getApplicationsSinceTimestamp(String referrerId, long timestamp) {
        try {
            QueryConditional queryConditional = QueryConditional
                .sortGreaterThanOrEqualTo(k -> k
                    .partitionValue(referrerId)
                    .sortValue(timestamp));

            return dbStore.queryByIndex(
                ApplicationMetadata.referrerIdIndexName,
                queryConditional,
                null
            );
        } catch (DynamoDbException e) {
            throw new DynamoDBOperationException(
                String.format("Failed to fetch applications for referrerId: %s since timestamp: %d", 
                    referrerId, timestamp), e);
        }
    }

    public Application getLatestApplicationByCandidateAndCompany(String candidateId, String companyId) {
    List<Application> applications = getByCandidateId(candidateId);
    return applications.stream()
        .filter(app -> app.getCompanyId().equals(companyId))
        .max(Comparator.comparing(Application::getCreatedTimestamp))
        .orElseThrow(() -> new InvalidInputException("No application found"));
}

}