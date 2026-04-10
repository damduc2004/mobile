package com.example.firebasebt.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TimeFormatter {
    private static final SimpleDateFormat DATE_TIME_FORMAT =
            new SimpleDateFormat("EEE, dd/MM - HH:mm", Locale.forLanguageTag("vi-VN"));

    private TimeFormatter() {
    }

    public static String formatDateTime(long millis) {
        return DATE_TIME_FORMAT.format(new Date(millis));
    }
}
