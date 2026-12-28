package com.dormease.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * ISO-8601 date formatting, parsing, and contract/overdue helpers using java.time.
 */
public final class DateUtil {
    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private DateUtil() {}

    public static String format(LocalDate date) {
        return date == null ? "" : ISO_DATE.format(date);
    }

    public static String formatDisplay(LocalDate date) {
        return date == null ? "—" : DISPLAY_DATE.format(date);
    }

    public static LocalDate parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), ISO_DATE);
    }

    public static LocalDate parseRequired(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required (YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(text.trim(), ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must use YYYY-MM-DD format.");
        }
    }

    public static String currentMonth() {
        return YearMonth.now().format(MONTH_FORMAT);
    }

    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    public static boolean isExpiringWithin(LocalDate endDate, LocalDate today, int daysThreshold) {
        if (endDate == null) {
            return false;
        }
        long remaining = ChronoUnit.DAYS.between(today, endDate);
        return remaining >= 0 && remaining <= daysThreshold;
    }

    public static boolean isExpired(LocalDate endDate, LocalDate today) {
        return endDate != null && endDate.isBefore(today);
    }
}
