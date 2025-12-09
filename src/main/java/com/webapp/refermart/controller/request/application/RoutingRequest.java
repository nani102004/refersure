package com.webapp.refermart.controller.request.application;

import com.webapp.refermart.model.Status;
import jakarta.validation.Valid;
import lombok.Data;


@Data
public class RoutingRequest {
    private String applicationId;
    private Status status;
    
    @Valid
    private ApplicationCreationRequest creationRequest;
}
