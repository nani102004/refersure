package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.SubscriptionRequest;
import com.webapp.refermart.controller.response.UserSubscriptionDTO;
import com.webapp.refermart.model.ddb.SubscriptionPlan;
import com.webapp.refermart.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.webapp.refermart.constant.SecurityConstants.API_ENDPOINT_PREFIX;
import static com.webapp.refermart.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;

@RestController
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @Autowired
    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping(API_ENDPOINT_PREFIX + "/subscription/refresh")
    public ResponseEntity<Void> refreshSubscription(@RequestBody @Valid SubscriptionRequest subscriptionRequest) {
        subscriptionService.handlePlanRefresh(subscriptionRequest.getSubscriptionId(), subscriptionRequest.getUserId());
        return ResponseEntity.ok().build();
    }

//    @PostMapping(API_ENDPOINT_PREFIX + "/subscription")
//    public ResponseEntity<Void> createSubscription(@RequestBody @Valid SubscriptionRequest subscriptionRequest) {
//        subscriptionService.handlePlanPurchase(subscriptionRequest.getSubscriptionId(), subscriptionRequest.getUserId());
//        return ResponseEntity.ok().build();
//    }

    @GetMapping(PUBLIC_ENDPOINT_PREFIX + "/subscription")
    public ResponseEntity<List<SubscriptionPlan>> getSubscriptionPlans() {
        List<SubscriptionPlan> subscriptionPlans = subscriptionService.getAllActivePlans();
        return ResponseEntity.ok(subscriptionPlans);
    }

    @GetMapping(API_ENDPOINT_PREFIX + "/subscription/user")
    public UserSubscriptionDTO getUserSubscriptionPlan() {
        return subscriptionService.getUserSubscription();
    }
}
