package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static com.webapp.refermart.constant.SecurityConstants.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EndpointConstants {

    public static final String FORWARD_SLASH = "/";

    //Authentication
    public static final String AUTH_HANDLER_PATH = AUTH_ENDPOINT_PREFIX + "/handle";

    //Registration
    public static final String CANDIDATE_REGISTRATION_PATH =  REGISTER_ENDPOINT_PREFIX + CANDIDATE_ENDPOINT_PREFIX;
    public static final String REFERRED_REGISTRATION_PATH =  REGISTER_ENDPOINT_PREFIX + REFERRER_ENDPOINT_PREFIX;

    // Feature Flags
    public static final String FEATURE_FLAGS_BASE = "/api/feature-flags";

}
