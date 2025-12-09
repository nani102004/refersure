package com.webapp.refermart.controller;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.ReferralRequest;
import com.webapp.refermart.controller.request.application.UpdateApplicationStatusRequest;
import com.webapp.refermart.controller.response.CandidateApplicationResponse;
import com.webapp.refermart.controller.response.ReferrerApplication;
import com.webapp.refermart.model.ddb.Application;
import com.webapp.refermart.service.ApplicationService;
import com.webapp.refermart.service.SqsMessageProcessorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.webapp.refermart.constant.SecurityConstants.*;

@RestController
public class ApplicationController {
    private final ApplicationService jobApplicationService;
    private final SqsMessageProcessorService sqsMessageProcessorService;
    public ApplicationController(ApplicationService jobApplicationService, SqsMessageProcessorService sqsMessageProcessorService) {
        this.jobApplicationService = jobApplicationService;
        this.sqsMessageProcessorService = sqsMessageProcessorService;
    }

    @PostMapping(APPLICATION_ENDPOINT_PREFIX + "/create")
    public ResponseEntity<Void> createJobApplication(@Valid @RequestBody final ReferralRequest referralRequest) {
        String userId = UserContextProvider.getUserIdOrException();
        referralRequest.setCandidateId(userId);
        jobApplicationService.createApplication(referralRequest) ;
        return ResponseEntity.ok().build() ;
    }

    @GetMapping(REFERRER_ENDPOINT_PREFIX + "/{referrer_id}/applications")
    public List<ReferrerApplication> getReferrerApplications(@PathVariable String referrer_id) {
        return jobApplicationService.getReferrerApplications(referrer_id);
    }

    @PatchMapping(APPLICATION_ENDPOINT_PREFIX + "/{application_id}/status")
    public ResponseEntity<Void> updateApplicationStatus(
        @PathVariable String application_id,
        @Valid @RequestBody UpdateApplicationStatusRequest request
    ) {
        jobApplicationService.updateApplicationStatus(application_id, request.getStatus());
        return ResponseEntity.ok().build();
    }

    @GetMapping(APPLICATION_ENDPOINT_PREFIX + "/{application_id}")
    public ResponseEntity<Application> getApplication(@PathVariable("application_id") String applicationId) {
        return ResponseEntity.ok(jobApplicationService.getApplicationOrException(applicationId));
    }

    @GetMapping(CANDIDATE_ENDPOINT_PREFIX + "/{candidateId}/applications")
    public ResponseEntity<List<CandidateApplicationResponse>> getCandidateApplications(
        @PathVariable final String candidateId
    ) {
        List<CandidateApplicationResponse> candidateApplications = jobApplicationService.getCandidateApplications(candidateId);
        return ResponseEntity.ok(candidateApplications);
    }

    @PostMapping("/lambda/assignment-cron")
    public ResponseEntity<Void> triggerAssignmentCron(){
        sqsMessageProcessorService.fetchAndProcessAllMessages();
        return ResponseEntity.ok().build();
    }




}