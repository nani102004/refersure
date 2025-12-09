package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.RateLimitRecord;
import org.springframework.stereotype.Service;

@Service
public class RateLimitRecordDAO extends AbstractDBDAO<RateLimitRecord> {
    public RateLimitRecordDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(RateLimitRecord.class));
    }
}
