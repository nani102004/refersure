package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailOtpRequest {

    @NotBlank
    @Email
    private String emailId;

    @NotBlank
    @Email
    private String workEmailId;

    @NotBlank
    private String company ;

}

