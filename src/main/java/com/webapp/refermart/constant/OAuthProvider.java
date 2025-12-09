package com.webapp.refermart.constant;

import lombok.Getter;
import java.util.HashMap;
import java.util.Map;

@Getter
public enum OAuthProvider {

    GOOGLE(OAuthConstants.GoogleOAuthConstants.REGISTRATION_ID),
    LINKEDIN(OAuthConstants.LinkedinOAuthConstants.REGISTRATION_ID);

    private static final Map<String, OAuthProvider> REGISTRATION_ID_TO_PROVIDER_MAP = new HashMap<>();

    static {
        for (OAuthProvider provider : values()) {
            REGISTRATION_ID_TO_PROVIDER_MAP.put(provider.getRegistrationId(), provider);
        }
    }

    private final String registrationId;

    OAuthProvider(final String registrationId) {
        this.registrationId = registrationId;
    }

    public static OAuthProvider fromRegistrationId(final String registrationId) {
        return REGISTRATION_ID_TO_PROVIDER_MAP.get(registrationId);
    }
}
