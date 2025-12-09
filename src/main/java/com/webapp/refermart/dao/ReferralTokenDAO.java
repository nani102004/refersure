package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.ReferralToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReferralTokenDAO extends AbstractDBDAO<ReferralToken> {

    @Autowired
    public ReferralTokenDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(ReferralToken.class));
    }

    public List<ReferralToken> fetchByReferrerId(final String referrerId) {
        return getAllFromIndex(referrerId, "referrerId-index");
    }
}
