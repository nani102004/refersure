package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.concurrent.TimeUnit;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtConstants {

    public static final String ROLE_CLAIM_KEY = "role";
    public static final String STATELESS_PASSWORD = "stateless";
    public static final long ACCESS_TOKEN_TIMEOUT_MILLIS = TimeUnit.HOURS.toMillis(1);
    public static final long ACCESS_TOKEN_TIMEOUT_SECONDS = TimeUnit.HOURS.toSeconds(1);
    public static final long REFRESH_TOKEN_TIMEOUT_MILLIS = TimeUnit.DAYS.toMillis(7);
    public static final long REFRESH_TOKEN_TIMEOUT_SECONDS = TimeUnit.DAYS.toSeconds(7);

}
