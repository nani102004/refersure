package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OAuthConstants {

    public static final String REDIRECT_URI_TEMPLATE = "{baseUrl}/login/oauth2/code/{registrationId}";
    public static final String SCOPE_OPENID = "openid";
    public static final String SCOPE_PROFILE = "profile";
    public static final String SCOPE_EMAIL = "email";
    public static final String USER_NAME_ATTRIBUTE = "sub";

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class GoogleOAuthConstants {
        public static final String CLIENT_NAME = "Google";
        public static final String REGISTRATION_ID = "google";
        public static final String AUTHORIZATION_URI = "https://accounts.google.com/o/oauth2/auth";
        public static final String TOKEN_URI = "https://oauth2.googleapis.com/token";
        public static final String USER_INFO_URI = "https://www.googleapis.com/oauth2/v3/userinfo";
        public static final String JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class LinkedinOAuthConstants {
        public static final String CLIENT_NAME = "Linkedin";
        public static final String REGISTRATION_ID = "linkedin";
        public static final String AUTHORIZATION_URI = "https://www.linkedin.com/oauth/v2/authorization";
        public static final String TOKEN_URI = "https://www.linkedin.com/oauth/v2/accessToken";
        public static final String USER_INFO_URI = "https://api.linkedin.com/v2/me";
        public static final String JWK_SET_URI = "https://www.linkedin.com/oauth/openid/jwks";
    }

}

