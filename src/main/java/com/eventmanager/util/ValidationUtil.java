package com.eventmanager.util;

import com.eventmanager.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Shared server-side input parsing and validation helpers.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static String requireNonBlank(String value, String fieldName, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    public static String optionalTrimmed(String value, int maxLength, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    public static String requireEmail(String email) {
        String clean = requireNonBlank(email, "Email", 180).toLowerCase();
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        return clean;
    }

    public static String requirePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long.");
        }
        if (password.length() > 72) {
            throw new ValidationException("Password must not exceed 72 characters.");
        }
        return password;
    }

    public static long requireLong(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Invalid " + fieldName + " value.");
        }
    }

    public static Long optionalLong(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static int requireIntInRange(String raw, String fieldName, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < min || val > max) {
                throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    public static BigDecimal requireNonNegativeMoney(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            BigDecimal amount = new BigDecimal(raw.trim());
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException(fieldName + " cannot be negative.");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new ValidationException("Invalid " + fieldName + " amount.");
        }
    }

    public static LocalDate requireDate(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Invalid date format for " + fieldName + ".");
        }
    }

    public static LocalTime requireTime(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return LocalTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Invalid time format for " + fieldName + ".");
        }
    }

    public static LocalTime optionalTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Invalid optional time format.");
        }
    }

    public static LocalDateTime requireDateTime(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Invalid date/time format for " + fieldName + ".");
        }
    }

    public static LocalDateTime optionalDateTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Invalid optional date/time format.");
        }
    }

    public static <E extends Enum<E>> E parseEnum(Class<E> enumClass, String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return Enum.valueOf(enumClass, raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("Invalid " + fieldName + " option.");
        }
    }
}
