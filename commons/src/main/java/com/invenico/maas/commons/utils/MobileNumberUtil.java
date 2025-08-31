package com.invenico.maas.commons.utils;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import lombok.experimental.UtilityClass;

import java.util.regex.Pattern;

@UtilityClass
public final class MobileNumberUtil {

    // Local format: 0 + (71|73|77|78) + 7 digits  -> total 10 digits, e.g. 0771234567
    private static final Pattern LOCAL_PATTERN = Pattern.compile("^(071|073|077|078)\\d{7}$");

    // International format: 263 + (71|73|77|78) + 7 digits -> total 12 digits, e.g. 263771234567
    private static final Pattern INTL_PATTERN = Pattern.compile("^263(71|73|77|78)\\d{7}$");

    // Allowed raw input characters before cleanup: digits, spaces, +, and -
    private static final Pattern ALLOWED_CHARS = Pattern.compile("^[0-9+\\-\\s]+$");

    /**
     * Validate and format Zimbabwe mobile numbers (Econet, NetOne, Telecel).
     *
     * @param phoneNumber raw input (may contain spaces, hyphens, or leading +)
     * @return normalized number in "263xxxxxxxxx" format (no +, no separators)
     * @throws InvalidArgumentException if the number contains invalid characters or
     *                                  does not match allowed mobile patterns
     */
    public static String formatAndValidate(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new InvalidArgumentException("Phone number cannot be null or empty");
        }

        // reject disallowed special characters early
        if (!ALLOWED_CHARS.matcher(phoneNumber).matches()) {
            throw new InvalidArgumentException("Phone number contains invalid characters");
        }

        // remove whitespace and hyphens, then strip a leading plus sign
        String cleaned = phoneNumber.trim()
                .replaceAll("[\\s\\-]", "")
                .replaceFirst("^\\+", "");

        // if local format (starts with 0 and matches local pattern) -> convert to intl
        if (LOCAL_PATTERN.matcher(cleaned).matches()) {
            cleaned = "263" + cleaned.substring(1); // drop leading 0, prefix with 263
        }

        // If cleaned already matches international pattern, good; otherwise reject
        if (!INTL_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidArgumentException("Invalid Zimbabwe mobile number format");
        }

        return cleaned;
    }
}
