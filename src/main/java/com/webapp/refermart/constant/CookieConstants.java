package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.utils.ImmutableMap;

import java.util.Map;

import static com.webapp.refermart.constant.EndpointConstants.AUTH_HANDLER_PATH;
import static com.webapp.refermart.constant.EndpointConstants.FORWARD_SLASH;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CookieConstants {

    public static final String ACCESS_TOKEN_COOKIE_NAME = "ACCESS-TOKEN";
    public static final String REFRESH_TOKEN_COOKIE_NAME = "REFRESH-TOKEN";
    public static final String ROLE_COOKIE_NAME = "ROLE-COOKIE";
    public static final String REFERRAL_TOKEN_COOKIE_NAME = "REFERRAL-TOKEN";
    public static Map<String, String> TOKEN_COOKIES_NAME_PATH_MAP = ImmutableMap.of(
            ACCESS_TOKEN_COOKIE_NAME, FORWARD_SLASH,
            REFRESH_TOKEN_COOKIE_NAME, AUTH_HANDLER_PATH
    );
}
