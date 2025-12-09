package com.webapp.refermart.controller.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PhoneOtpRequest {
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
}
