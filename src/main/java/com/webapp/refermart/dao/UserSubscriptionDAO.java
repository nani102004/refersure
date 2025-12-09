package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.UserSubscription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSubscriptionDAO extends AbstractDBDAO<UserSubscription> {
    @Autowired
    public UserSubscriptionDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(UserSubscription.class));
    }

    public List<UserSubscription> fetchByUserId(final String userId) {
        return dbStore.getItemsFromIndex(userId, "userId-index");
    }
}
