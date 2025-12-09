package com.webapp.refermart.controller.request.candidate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class CreateCandidateRequest {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    
    @NotBlank(message = "Resume File Key is required")
    private String resumeFileKey;
    
    @URL(message = "Invalid LinkedIn URL format")
    private String linkedInUrl;

    @NotBlank(message = "Phone Number is required")
    @Pattern(regexp = "^\\+?91[0-9]{10}$", message = "Invalid phone number format")
    private String phoneNumber;
}