package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityConstants {

    public static final String API_VERSION = "v1";
    public static final String API_ENDPOINT_PREFIX = "/api/" + API_VERSION;
    public static final String PUBLIC_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/public";
    public static final String AUTH_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/auth";
    public static final String LOGIN_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/login";
    public static final String CANDIDATE_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/candidate";
    public static final String REFERRER_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/referrer";
    public static final String USER_PROFILE_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/userprofile";
    public static final String REGISTER_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/register";
    public static final String COMPANIES_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/companies";
    public static final String APPLICATION_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/application";
    public static final String SUBSCRIPTION_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/subscription";
    public static final String OAUTH_AUTHORIZATION_ENDPOINT_PREFIX = "/oauth2/authorization";
    public static final String OAUTH_REDIRECTION_ENDPOINT_PREFIX = "/login/oauth2/code";
    public static final String MATCH_ALL_PATTERN = "/**";
    public static final String WILDCARD_PATTERN = "/*";
    public static final String INTERNAL_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/internal";
    public static final String RESUMES_ENDPOINT_PREFIX = INTERNAL_ENDPOINT_PREFIX + "/resume";
    public static final String FILE_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/file";
    public static final String MARKETPLACE_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/marketplace";
    public static final String PAYMENT_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/payment";
    public static final String VERIFICATION_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/verification";
    public static final String NOTIFICATION_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/notification";
    public static final String FEEDBACK_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/feedback";
    public static final String REFERRER_PAYOUT_ENDPOINT = API_ENDPOINT_PREFIX + "/payout";
}
