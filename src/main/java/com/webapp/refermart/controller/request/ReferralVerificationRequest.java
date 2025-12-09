package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReferralVerificationRequest {
    @NotBlank
    private String applicationId ;
    @NotBlank
    private String referrerId ;
}
