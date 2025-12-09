package com.webapp.refermart.exception.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExceptionHandlerConstants {

    public static final String SERVICE_ERROR_DEFAULT_MESSAGE = "Internal server error. Please try again later.";
    public static final String CLIENT_ERROR_DEFAULT_MESSAGE = "Invalid input data.";
    public static final String UNAUTHORIZED_ACCESS_DEFAULT_MESSAGE = "User not authorized";

}
