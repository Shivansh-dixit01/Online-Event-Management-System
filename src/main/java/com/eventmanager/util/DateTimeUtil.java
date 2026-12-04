package com.eventmanager.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Java 17 java.time formatting utilities for consistent UI rendering.
 */
public final class DateTimeUtil {
    public static final DateTimeFormatter DATE_DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter TIME_DISPLAY = DateTimeFormatter.ofPattern("hh:mm a");
    public static final DateTimeFormatter DATETIME_DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    public static final DateTimeFormatter HTML_DATETIME_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private DateTimeUtil() {
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_DISPLAY);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "-" : time.format(TIME_DISPLAY);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DATETIME_DISPLAY);
    }

    public static String formatForHtmlInput(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(HTML_DATETIME_LOCAL);
    }
}
