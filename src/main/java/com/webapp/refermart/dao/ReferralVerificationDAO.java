package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.ReferralVerification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReferralVerificationDAO extends AbstractDBDAO<ReferralVerification> {

    @Autowired
    public ReferralVerificationDAO(DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(ReferralVerification.class));
    }

    public List<ReferralVerification> getByReferrerId(String referrerId) {
        return getAllFromIndex(referrerId, "referrerId-timestamp-index");
    }
}