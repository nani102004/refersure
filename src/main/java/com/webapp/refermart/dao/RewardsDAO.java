package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.Rewards;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RewardsDAO extends AbstractDBDAO<Rewards>{
    @Autowired
    public RewardsDAO(final DBStoreFactory dbStoreFactory)  {
        super(dbStoreFactory.getStore(Rewards.class));
    }
}
