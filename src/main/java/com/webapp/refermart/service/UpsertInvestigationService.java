package com.webapp.refermart.service;

import com.webapp.refermart.controller.request.ReferralRequest;
import com.webapp.refermart.dao.InvestigationDAO;
import com.webapp.refermart.model.InvestigationStatus;
import com.webapp.refermart.model.ddb.ApplicationMetadata;
import com.webapp.refermart.model.ddb.Investigation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UpsertInvestigationService {
    private final InvestigationDAO investigationDAO;

    @Autowired
    public UpsertInvestigationService(InvestigationDAO investigationDAO) {
        this.investigationDAO = investigationDAO;
    }

    public void upsertInvestigationRequest(String userId, ReferralRequest referralRequest) {
        Optional<Investigation> optionalInvestigation = investigationDAO.fetch(userId);

        ApplicationMetadata metadata = ApplicationMetadata.builder()
            .companyId(referralRequest.getCompanyId())
            .premiumUser(referralRequest.isPremiumUser())
            .writeUp(referralRequest.getWriteUp())
            .jobLink(referralRequest.getJobLink())
            .createdAt(Instant.now())
            .build();

        if (optionalInvestigation.isPresent()) {
            Investigation investigation = optionalInvestigation.get();

            List<ApplicationMetadata> requests = investigation.getApplicationRequests();
            if (requests == null) {
                requests = new ArrayList<>();
            }
            requests.add(metadata);

            investigation.setApplicationRequests(requests);
            investigation.setUpdatedAt(Instant.now());

            investigationDAO.update(investigation);
        } else {
            investigationDAO.create(Investigation.builder()
                .userId(userId)
                .applicationRequests(List.of(metadata))
                .status(InvestigationStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build());
        }
    }
}
