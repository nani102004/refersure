package com.webapp.refermart.util;

import com.webapp.refermart.constant.FeatureFlagsConstants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FeatureFlagUtil {

    public static String userScopeKey(String userId) {
        return FeatureFlagsConstants.USER_SCOPE_PREFIX + userId;
    }

    public static String globalScopeKey() {
        return FeatureFlagsConstants.GLOBAL_SCOPE_KEY;
    }
}
