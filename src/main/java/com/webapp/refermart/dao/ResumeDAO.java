package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.tableMetadata.ResumeMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;

@Service
public class ResumeDAO extends AbstractDBDAO<Resume> {

    @Autowired
    public ResumeDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(Resume.class));
    }
}
