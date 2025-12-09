package com.webapp.refermart.constant;

import lombok.Getter;

@Getter
public enum ParameterStoreKeys {

    JWT_SECRET_KEY("JWTSecretKey"),
    OAUTH_CLIENT_ID_PREFIX("oauth-client-id-"),
    OAUTH_CLIENT_SECRET_PREFIX("oauth-client-secret-"),
    GEMINI_API_KEY("GeminiAPIKey"),
    RAZORPAY_KEY_ID("razorpay-key-id"),
    RAZORPAY_KEY_SECRET("razorpay-key-secret"),
    RAZORPAY_WEBHOOK_SECRET("razorpay-webhook-secret");

    private final String key;

    ParameterStoreKeys(String key) {
        this.key = key;
    }
}
