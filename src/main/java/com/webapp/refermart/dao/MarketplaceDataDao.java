package com.webapp.refermart.dao;

import com.webapp.refermart.model.MarketplaceStatus;
import com.webapp.refermart.model.ddb.MarketplaceData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.*;

@Service
public class MarketplaceDataDao extends AbstractDBDAO<MarketplaceData> {

    @Autowired
    public MarketplaceDataDao(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(MarketplaceData.class));
    }

    public List<MarketplaceData> getMarketplaceListingsByUser(final String userId) {
        return dbStore.getItemsFromIndex(userId, "userId-index");
    }

    public List<MarketplaceData> getByCompanyIdIncludingStatuses(String companyId, List<MarketplaceStatus> includeStatuses) {
        if (includeStatuses == null || includeStatuses.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, String> expressionNames = new HashMap<>();
        expressionNames.put("#status", "status");

        Map<String, AttributeValue> expressionValues = new HashMap<>();
        StringJoiner filterConditions = new StringJoiner(" OR ");

        for (int i = 0; i < includeStatuses.size(); i++) {
            String placeholder = ":status" + i;
            filterConditions.add("#status = " + placeholder);
            expressionValues.put(placeholder, AttributeValue.builder().s(includeStatuses.get(i).name()).build());
        }

        String filterExpressionStr = filterConditions.toString();

        Expression filterExpression = Expression.builder()
            .expression(filterExpressionStr)
            .expressionNames(expressionNames)
            .expressionValues(expressionValues)
            .build();

        QueryConditional queryConditional = QueryConditional
            .keyEqualTo(Key.builder().partitionValue(companyId).build());

        return dbStore.queryByIndex("companyId-index", queryConditional, filterExpression);
    }


    public Optional<MarketplaceData> getByUserCompanyAndReferrerIdSingle(String userId, String companyId, String referrerId) {
        if (userId == null || companyId == null || referrerId == null) {
            return Optional.empty();
        }

        Map<String, String> expressionNames = Map.of(
            "#companyId", "companyId",
            "#referrerId", "referrerId"
        );

        Map<String, AttributeValue> expressionValues = Map.of(
            ":companyId", AttributeValue.fromS(companyId),
            ":referrerId", AttributeValue.fromS(referrerId)
        );

        Expression filterExpression = Expression.builder()
            .expression("#companyId = :companyId AND #referrerId = :referrerId")
            .expressionNames(expressionNames)
            .expressionValues(expressionValues)
            .build();

        QueryConditional queryConditional = QueryConditional
            .keyEqualTo(Key.builder().partitionValue(userId).build());

        List<MarketplaceData> results = dbStore.queryByIndex("userId-index", queryConditional, filterExpression);

        return results.stream().findFirst();
    }

}




