package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentRequestDTO {
    @NotBlank
    private String planId;
    private boolean international;
}
