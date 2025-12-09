package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.TremendousRewardRequest;
import com.webapp.refermart.model.dto.TremendousResponseExtract;
import com.webapp.refermart.service.RewardsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/reward")
public class RewardsController {

    private final RewardsService tremendousService;

    @Autowired
    public RewardsController(RewardsService tremendousService) {
        this.tremendousService = tremendousService;
    }

    @PostMapping("/send")
    public Mono<ResponseEntity<TremendousResponseExtract>> sendReward(
            @RequestBody @Valid TremendousRewardRequest tremendousRewardRequest) {
        return tremendousService.sendReward(tremendousRewardRequest)
                .map(response -> ResponseEntity.ok(response)) ;
    }
}
