package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.application.RoutingRequest;
import com.webapp.refermart.service.RoutingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.webapp.refermart.constant.SecurityConstants.INTERNAL_ENDPOINT_PREFIX;

@Slf4j
@RestController
@RequestMapping(INTERNAL_ENDPOINT_PREFIX + "/routing")
public class RoutingController {
    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @PostMapping
    public ResponseEntity<Void> handleRouting(@RequestBody @Valid RoutingRequest request) {
        log.info("Processing routing request: applicationId={}, triggerStatus={}", 
            request.getApplicationId(), request.getStatus());
        routingService.handleRoutingRequest(request);
        return ResponseEntity.ok().build();
    }
}