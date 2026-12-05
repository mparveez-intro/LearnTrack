package com.airtribe.learntrack.util;

import com.airtribe.learntrack.exception.InvalidInputException;

import java.util.regex.Pattern;

/**
 * Static helpers for validating and parsing user input.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private InputValidator() {
    }

    /** Parses a String into an int, wrapping NumberFormatException. */
    public static int parseInt(String raw, String fieldName) throws InvalidInputException {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a whole number, but got: '" + raw + "'");
        }
    }

    /** Parses an int and checks it is strictly positive. */
    public static int parsePositiveInt(String raw, String fieldName) throws InvalidInputException {
        int value = parseInt(raw, fieldName);
        if (value <= 0) {
            throw new InvalidInputException(fieldName + " must be greater than 0.");
        }
        return value;
    }

    public static String requireNonBlank(String value, String fieldName) throws InvalidInputException {
        if (isBlank(value)) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    /** Returns null for a blank (optional) email, otherwise validates the format. */
    public static String validateOptionalEmail(String email) throws InvalidInputException {
        if (isBlank(email)) {
            return null;
        }
        String trimmed = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidInputException("Invalid email format: " + trimmed);
        }
        return trimmed;
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
