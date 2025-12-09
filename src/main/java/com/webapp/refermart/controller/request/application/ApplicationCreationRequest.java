package com.webapp.refermart.controller.request.application;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationCreationRequest {
    @NotBlank(message = "Candidate ID is required")
    private String candidateId;
    
    @NotBlank(message = "Company ID is required")
    private String companyId;
    
    @NotBlank(message = "Job link is required")
    private String jobLink;
    
    @NotBlank(message = "WriteUp is required")
    private String writeUp;

    @NotBlank(message = "Resume Id is required")
    private String resumeId;
}
