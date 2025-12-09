package com.webapp.refermart.util;

import com.webapp.refermart.constant.OAuthProvider;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.service.ParameterStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OAuthUtil {

    private final ParameterStoreService parameterStoreService;

    @Autowired
    public OAuthUtil(final ParameterStoreService parameterStoreService) {
        this.parameterStoreService = parameterStoreService;
    }

    public String getClientId(final OAuthProvider provider) {
        return parameterStoreService.getParameterValue(
                ParameterStoreKeys.OAUTH_CLIENT_ID_PREFIX.getKey() + provider.getRegistrationId());
    }

    public String getClientSecret(final OAuthProvider provider) {
        return parameterStoreService.getParameterValue(
                ParameterStoreKeys.OAUTH_CLIENT_SECRET_PREFIX.getKey() + provider.getRegistrationId());
    }

}

