package com.webapp.refermart.controller.request;

import com.webapp.refermart.model.Status;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder 
public class ReferralRequest {
    private String candidateId;

    @NotBlank
    private String companyId;

    @NotBlank
    private String jobLink;

    private String writeUp;
    private String resumeFileKey;
    private boolean premiumUser;
    private String referrerId;
    private Status status; 
}
