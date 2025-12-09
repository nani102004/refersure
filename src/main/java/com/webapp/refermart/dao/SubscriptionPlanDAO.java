package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.SubscriptionPlan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionPlanDAO extends AbstractDBDAO<SubscriptionPlan> {
    @Autowired
    public SubscriptionPlanDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(SubscriptionPlan.class));
    }
}
