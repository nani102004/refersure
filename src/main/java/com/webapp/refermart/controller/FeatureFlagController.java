package com.webapp.refermart.controller;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.FeatureFlagRequest;
import com.webapp.refermart.controller.response.FeatureFlagResponse;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.FeatureFlagType;
import com.webapp.refermart.service.FeatureFlagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.Map;
import static com.webapp.refermart.constant.EndpointConstants.FEATURE_FLAGS_BASE;

@Slf4j
@RestController
@RequestMapping(FEATURE_FLAGS_BASE)
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    public FeatureFlagController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @PostMapping("/internal/check")
    public ResponseEntity<FeatureFlagResponse> isFeatureEnabled(@RequestBody FeatureFlagRequest request) {
        validateFeatureFlagRequest(request);
        Map<String, Boolean> userFeatureStatus =
                featureFlagService.getFeatureStatusForUsers(request.getFeatureName(), request.getUserIds());

        FeatureFlagResponse response = new FeatureFlagResponse(
                request.getFeatureName().name(),
                userFeatureStatus
        );
        return ResponseEntity.ok(response);
    }

    private void validateFeatureFlagRequest(FeatureFlagRequest request){
        if(request.getFeatureName()==null){
            throw new InvalidInputException("Feature name cannot be null");
        }

        if(CollectionUtils.isEmpty(request.getUserIds())){
            throw new InvalidInputException("User list cannot be empty");
        }
    }


    @PostMapping("/set/global")
    public ResponseEntity<Void> setGlobalFlag(
            @RequestParam FeatureFlagType featureName,
            @RequestParam boolean enabled) {

        featureFlagService.setGlobalFlag(featureName, enabled);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/set/user")
    public ResponseEntity<Void> setUserFlag(
            @RequestParam FeatureFlagType featureName,
            @RequestParam String userId,
            @RequestParam boolean enabled) {

        featureFlagService.setUserFlag(featureName, userId, enabled);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check")
    public ResponseEntity<FeatureFlagResponse> internalCheck(@RequestParam FeatureFlagType featureName) {

        final String userId = UserContextProvider.getUserIdOrException();

        Map<String, Boolean> userFeatureStatus =
                featureFlagService.getFeatureStatusForUsers(featureName, Collections.singletonList(userId));

        FeatureFlagResponse response = new FeatureFlagResponse(
                featureName.name(),
                userFeatureStatus
        );

        return ResponseEntity.ok(response);
    }
}
