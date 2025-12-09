package com.webapp.refermart.util;

import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

final public class DateTimeUtil {
    public static String getCurrentMonthYear() {
        YearMonth current = YearMonth.now();
        return current.getMonth().name() + " " + current.getYear();
    }

    public static final DateTimeFormatter AWS_AT_FORMATTER = DateTimeFormatter
        .ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        .withZone(ZoneOffset.UTC);
}
