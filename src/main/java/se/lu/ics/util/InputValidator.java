package se.lu.ics.util;

/**
 * Checks for text that the user types into the forms.
 */
public final class InputValidator {

    private InputValidator() {
        // Only static methods, so no objects of this class are needed
    }

    /**
     * Checks that a text is a whole number of zero or more, like "42".
     * At most 9 digits, so the number always fits in an int.
     */
    public static boolean isWholeNumber(String text) {
        return text.trim().matches("\\d{1,9}");
    }
}
