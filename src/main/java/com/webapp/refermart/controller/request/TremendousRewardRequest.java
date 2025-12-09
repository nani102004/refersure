package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TremendousRewardRequest {
    @NotBlank
    private String referrerEmail;
    private Double amount;
}
