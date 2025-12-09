package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubscriptionRequest {
    @NotBlank
    private String userId;
    @NotBlank
    private String subscriptionId;
}
