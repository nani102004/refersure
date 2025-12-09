package com.webapp.refermart.service;

import com.webapp.refermart.dao.FeatureFlagDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.FeatureFlagType;
import com.webapp.refermart.model.ddb.FeatureFlag;
import com.webapp.refermart.util.FeatureFlagUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FeatureFlagService {


    private FeatureFlagDAO featureFlagDAO;

    public FeatureFlagService(FeatureFlagDAO featureFlagDAO){
        this.featureFlagDAO=featureFlagDAO;
    }

    public Map<String, Boolean> getFeatureStatusForUsers(FeatureFlagType featureFlag, List<String> userIds) {
        Map<String, Boolean> userFeatureStatus = new HashMap<>();
        boolean globalFlag = featureFlagDAO.getGlobalFlag(featureFlag.name())
                .map(FeatureFlag::getFeatureValue)
                .orElse(false);

        if (CollectionUtils.isNotEmpty(userIds)) {
            for (String userId : userIds) {
                Optional<FeatureFlag> userFlagOpt = featureFlagDAO.getUserOverride(featureFlag.name(), userId);

                boolean enabled = userFlagOpt
                        .map(FeatureFlag::getFeatureValue)
                        .orElse(globalFlag);

                userFeatureStatus.put(userId, enabled);
            }
        }

        return userFeatureStatus;
    }

    public void setUserFlag(FeatureFlagType featureFlag, String userId, boolean enabled) {
        if (StringUtils.isBlank(userId)) {
            throw new InvalidInputException("User ID cannot be empty");
        }
        saveFeatureFlag(featureFlag, FeatureFlagUtil.userScopeKey(userId), enabled);
    }

    public void setGlobalFlag(FeatureFlagType featureFlag, boolean enabled) {
        saveFeatureFlag(featureFlag, FeatureFlagUtil.globalScopeKey(), enabled);
    }

    private void saveFeatureFlag(FeatureFlagType featureFlagType, String userScope, boolean enabled) {
        FeatureFlag featureFlag = FeatureFlag.builder()
                .featureName(featureFlagType.name())
                .userScope(userScope)
                .featureValue(enabled)
                .build();

        featureFlagDAO.saveFeatureFlag(featureFlag);
    }
}
