package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyWorkEmailRequest {

    @NotBlank
    @Email
    private String workEmailId;

    @NotBlank
    private String companyId;

    @NotBlank
    private String otpCode;

}
