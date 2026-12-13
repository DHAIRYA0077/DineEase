package utils;

/**
 * Utility class providing validation methods for forms, fields, and numerical data.
 */
public class ValidationUtils {

    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidPositiveDouble(String text) {
        if (!isNotEmpty(text)) return false;
        try {
            double val = Double.parseDouble(text.trim());
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidNonNegativeDouble(String text) {
        if (!isNotEmpty(text)) return false;
        try {
            double val = Double.parseDouble(text.trim());
            return val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidPositiveInteger(String text) {
        if (!isNotEmpty(text)) return false;
        try {
            int val = Integer.parseInt(text.trim());
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return true; // Phone can be optional in some contexts
        String cleaned = phone.replaceAll("[^0-9]", "");
        return cleaned.length() >= 7 && cleaned.length() <= 15;
    }

    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) return true; // Email can be optional
        return email.contains("@") && email.contains(".");
    }
}
