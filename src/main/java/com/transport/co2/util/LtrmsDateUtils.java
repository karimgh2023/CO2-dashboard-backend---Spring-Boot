package com.transport.co2.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class LtrmsDateUtils {

    private static final DateTimeFormatter DAYDATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private LtrmsDateUtils() {
    }

    public static long toDayDate(LocalDate date) {
        return Long.parseLong(date.format(DAYDATE_FORMAT));
    }

    public static LocalDate fromDayDate(long dayDate) {
        return LocalDate.parse(String.valueOf(dayDate), DAYDATE_FORMAT);
    }
}
