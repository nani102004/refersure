package com.webapp.refermart.controller.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Map;

@Data
@AllArgsConstructor
public class FeatureFlagResponse {
    private String featureName;
    private Map<String, Boolean> userFeatureStatus;
}
