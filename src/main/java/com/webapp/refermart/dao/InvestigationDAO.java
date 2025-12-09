package com.webapp.refermart.dao;

import com.webapp.refermart.model.InvestigationStatus;
import com.webapp.refermart.model.ddb.Investigation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvestigationDAO extends AbstractDBDAO<Investigation> {

    @Autowired
    public InvestigationDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(Investigation.class));
    }

    public List<Investigation> getAllPendingInvestigations() {
        Map<String, String> expressionNames = new HashMap<>();
        expressionNames.put("#status", "status");

        Map<String, AttributeValue> expressionValues = new HashMap<>();
        expressionValues.put(":pending", AttributeValue.builder().s(InvestigationStatus.PENDING.name()).build());

        Expression filterExpression = Expression.builder()
            .expression("#status = :pending")
            .expressionNames(expressionNames)
            .expressionValues(expressionValues)
            .build();

        return dbStore.scan(filterExpression);
    }

}
