package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResumeParseWithFeedbackRequest {
    @NotBlank
    private String userId ;
    @NotBlank
    private String resumeKey ;
}
