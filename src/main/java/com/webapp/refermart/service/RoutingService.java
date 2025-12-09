package com.webapp.refermart.service;

import com.webapp.refermart.controller.request.ReferralRequest;
import com.webapp.refermart.controller.request.application.ApplicationCreationRequest;
import com.webapp.refermart.controller.request.application.RoutingRequest;
import com.webapp.refermart.dao.ApplicationDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.NoEligibleReferrerException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.Status;
import com.webapp.refermart.model.ddb.Application;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RoutingService {
    private final ApplicationDAO applicationDAO;
    private final ApplicationService applicationService;
    private final ReferrerAssignmentService referrerAssignmentService;

    public RoutingService(ApplicationDAO applicationDAO, ApplicationService applicationService, 
                          ReferrerAssignmentService referrerAssignmentService) {
        this.applicationDAO = applicationDAO;
        this.applicationService = applicationService;
        this.referrerAssignmentService = referrerAssignmentService;
    }

    public void handleRoutingRequest(RoutingRequest request) {
    if (request.getApplicationId() != null) {
        handleExistingApplication(request);
    } else if (request.getStatus() == Status.MATCHING 
               && request.getCreationRequest() != null) {
        handleNewApplication(request.getCreationRequest());
    } else {
        throw new InvalidInputException(
            "Invalid routing request: Either applicationId or creationRequest must be provided");
    }
}
    private void handleNewApplication(ApplicationCreationRequest creationRequest) {
    try {
            // First create application with MATCHING status
            ReferralRequest referralRequest = ReferralRequest.builder()
                .candidateId(creationRequest.getCandidateId())
                .companyId(creationRequest.getCompanyId())
                .jobLink(creationRequest.getJobLink())
                .writeUp(creationRequest.getWriteUp())
                .resumeFileKey(creationRequest.getResumeId())
                .premiumUser(false)
                .status(Status.MATCHING)
                .build();

            // Create application first to get an ID
            applicationService.createApplication(referralRequest);
            
            // Now find a referrer using the company ID
            String referrerId = referrerAssignmentService.findNewReferrerByCompany(
                creationRequest.getCompanyId(), 
                false
            );

            // Update application with referrer
            Application application = applicationDAO.getLatestApplicationByCandidateAndCompany(
                creationRequest.getCandidateId(),
                creationRequest.getCompanyId()
            );
            
            application.setReferrerId(referrerId);
            application.setStatus(Status.ASSIGNED);
            applicationDAO.update(application);

        } catch (NoEligibleReferrerException e) {
            Application application = applicationDAO.getLatestApplicationByCandidateAndCompany(
                creationRequest.getCandidateId(),
                creationRequest.getCompanyId()
            );
            application.setStatus(Status.REFERRER_UNAVAILABLE);
            applicationDAO.update(application);
        }
}

    private void handleExistingApplication(RoutingRequest request) {
        Application application = applicationDAO.fetch(request.getApplicationId())
            .orElseThrow(() -> new InvalidInputException(
                String.format("Application not found with ID: %s", request.getApplicationId())));

        // Check SLA breach condition
        if (request.getStatus() == Status.SLA_BREACHED 
            && application.getStatus() != Status.ASSIGNED) {
            log.info("Skipping SLA breach processing for non-assigned application: {}", 
                request.getApplicationId());
            return;
        }

        try {
        String newReferrerId = referrerAssignmentService.findNewReferrer(
            application.getApplicationId(), 
            true
        );
        if (newReferrerId != null) {
            // Referrer found case is handled in ReferrerAssignmentService
            log.info("Successfully assigned new referrer {} to application {}", 
                newReferrerId, application.getApplicationId());
        } else {
            // No referrer found case is handled in ReferrerAssignmentService
            log.warn("No eligible referrer found for application {}", 
                application.getApplicationId());
        }
    } catch (Exception e) {
        log.error("Failed to process referrer assignment", e);
        throw new ServiceException("Failed to assign referrer");
    }

        // Check retry limit
        if (application.hasExceededRetryLimit()) {
            updateApplicationStatus(application, Status.RETRIES_EXCEEDED);
            return;
        }

        if (application.getStatus() == Status.REFERRER_UNAVAILABLE) {
            log.info("Application {} is already marked as referrer unavailable", 
                request.getApplicationId());
            return;
        }


        if (application.getStatus() == Status.RETRIES_EXCEEDED) {
            log.info("Application {} has already exceeded retry limit", 
                request.getApplicationId());
            return;
        }

        if (application.getStatus() == Status.ASSIGNED) {
            try {
                String newReferrerId = referrerAssignmentService.findNewReferrer(
                    application.getApplicationId(), 
                    true
                );
                application.setReferrerId(newReferrerId);
                applicationDAO.update(application);
                log.info("Successfully reassigned referrer for application {}", 
                    request.getApplicationId());
            } catch (NoEligibleReferrerException e) {
                updateApplicationStatus(application, Status.REFERRER_UNAVAILABLE);
                log.warn("No eligible referrer found for reassignment of application {}", 
                    request.getApplicationId());
            }
            return;
        }
    }

    private void updateApplicationStatus(Application application, Status newStatus) {
        try {
            Application updatedApplication = Application.builder()
                .applicationId(application.getApplicationId())
                .applicationReferenceId(application.getApplicationReferenceId())
                .candidateId(application.getCandidateId())
                .companyId(application.getCompanyId())
                .jobLink(application.getJobLink())
                .resumeId(application.getResumeId())
                .writeUp(application.getWriteUp())
                .referrerId(application.getReferrerId())
                .status(newStatus)
            .retryCount(application.getRetryCount() + 1)
            .createdTimestamp(System.currentTimeMillis())
                .build();

            applicationDAO.update(updatedApplication);
            log.info("Updated application {} status to {}", application.getApplicationId(), newStatus);
        } catch (Exception e) {
            log.error("Failed to update application status", e);
            throw new ServiceException("Failed to update application status");
        }
    }
}