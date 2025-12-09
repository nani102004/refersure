package com.webapp.refermart.controller.request;

import com.webapp.refermart.model.FeatureFlagType;
import lombok.Data;
import java.util.List;

@Data
public class FeatureFlagRequest {
    private FeatureFlagType featureName;
    private List<String> userIds;
}
