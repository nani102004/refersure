package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.FeatureFlag;
import com.webapp.refermart.util.FeatureFlagUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FeatureFlagDAO extends AbstractDBDAO<FeatureFlag> {

    private final DynamoDBStore<FeatureFlag> dynamoStore;

    @Autowired
    public FeatureFlagDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(FeatureFlag.class));
        this.dynamoStore = (DynamoDBStore<FeatureFlag>) dbStoreFactory.getStore(FeatureFlag.class);
    }

    public Optional<FeatureFlag> getUserOverride(String featureName, String userId) {
        return super.fetch(featureName, FeatureFlagUtil.userScopeKey(userId));
    }

    public Optional<FeatureFlag> getGlobalFlag(String featureName) {
        return super.fetch(featureName, FeatureFlagUtil.globalScopeKey());
    }

    public void saveFeatureFlag(FeatureFlag flag) {
        this.create(flag);
    }

}
