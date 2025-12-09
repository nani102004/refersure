package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;



@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OtpConstants {

    public static final int OTP_EXPIRATION_SECONDS = 300;
    public static final String VERIFICATION_TYPE_EMAIL = "EMAIL";
    public static final String VERIFICATION_TYPE_PHONE = "PHONE";
    public static final String SMS_OTP_MESSAGE = "Your ReferSure verification code is: %s";

}
