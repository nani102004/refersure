package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.Status;
import lombok.Data;

import java.time.Instant;

@Data
public class CandidateApplicationResponse {
    private String applicationId;
    private String companyId;
    private String candidateName ;
    private String jobLink ;
    private Status status;
    private Instant lastUpdated ;
}
