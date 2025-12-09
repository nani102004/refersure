package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.CompanyDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyDetailsDAO extends AbstractDBDAO<CompanyDetails> {

    @Autowired
    public CompanyDetailsDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(CompanyDetails.class));
    }

    public List<CompanyDetails> getAllCompanies() {
        return this.getAllItems();
    }

}
