package com.webapp.refermart.constant;

import lombok.Getter;

import java.util.Map;

@Getter
public enum RateLimitConfig {

    USER_COMPANY_WRITEUP_LIMIT("writeup#user:{userId}#company:{companyId}", 1, 1800),
    USER_OTP_LIMIT("otp#type:{type}#user:{userId}", 3, 1800),;

    private final String keyTemplate;
    private final int limit;
    private final long windowInSeconds;

    RateLimitConfig(String keyTemplate, int limit, long windowInSeconds) {
        this.keyTemplate = keyTemplate;
        this.limit = limit;
        this.windowInSeconds = windowInSeconds;
    }

    public String buildKey(Map<String, String> values) {
        String key = keyTemplate;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            key = key.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        // Ensure no unresolved placeholders remain
        if (key.matches(".*\\{.+?}.*")) {
            throw new IllegalArgumentException("Missing placeholder value(s) in key: " + key);
        }

        return key;
    }
}
