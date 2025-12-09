package com.webapp.refermart.controller.request.candidate;

import org.hibernate.validator.constraints.URL;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCandidateRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    private String resumeFileKey;

    @URL(message = "Invalid LinkedIn URL format")
    private String linkedInUrl;

    @Pattern(regexp = "^\\+?91[0-9]{10}$", message = "Invalid phone number format")
    private String phoneNumber;
}