package com.webapp.refermart.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.webapp.refermart.service.ReferrerAssignmentService;

import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;

import static com.webapp.refermart.constant.SecurityConstants.REFERRER_ENDPOINT_PREFIX;
@Slf4j
@RestController
@RequestMapping(REFERRER_ENDPOINT_PREFIX)
public class ReferrerController {

    private final ReferrerAssignmentService referrerAssignmentService;

    @Autowired
    public ReferrerController(ReferrerAssignmentService referrerAssignmentService) {
        this.referrerAssignmentService = referrerAssignmentService;
    }

    @GetMapping("/dashboard")
    public String referrerHome() {
        return "Welcome to Referrer Dashboard!";
    }

    @PostMapping("/assign-referrer")
    public ResponseEntity<String> findNewReferrer(
            @RequestParam @NotBlank(message = "Application ID is required") String applicationId,
            @RequestParam(defaultValue = "true") boolean shouldFilterOldReferrers) {
        String newReferrerId = referrerAssignmentService.assignNewReferrer(applicationId, shouldFilterOldReferrers);
        return ResponseEntity.ok(newReferrerId);
    }

}