package util;

import java.util.regex.Pattern;

/**
 * Static helper methods for validating user input.
 * Keeping validation logic here avoids duplicating it across services.
 */
public class Validation {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Accepts 10 digit Indian mobile numbers, optionally prefixed with +91
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+91[- ]?)?[6-9]\\d{9}$");

    private Validation() {
        // utility class - prevent instantiation
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidYear(int year) {
        return year >= 1500 && year <= java.time.Year.now().getValue();
    }

    public static boolean isPositiveInteger(int value) {
        return value > 0;
    }
}
