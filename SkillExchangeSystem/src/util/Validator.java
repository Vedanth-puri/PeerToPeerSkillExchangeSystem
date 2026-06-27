package util;

/**
 * Provides static input validation methods used across the application.
 * All methods return a String:
 *   - null   -> input is valid
 *   - String -> error message explaining what is wrong
 *
 * This design lets you check and display the error in one step.
 */
public class Validator {

    // ─── General ──────────────────────────────────────────────────────────────

    /**
     * Checks that a text field is not null or blank.
     *
     * @param value     The input string to check
     * @param fieldName The label shown in the error (e.g. "Name", "Email")
     * @return null if valid, error message if invalid
     */
    public static String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return fieldName + " cannot be empty.";
        }
        return null;
    }

    /**
     * Checks that a string does not exceed a maximum character length.
     *
     * @param value     The input string to check
     * @param fieldName Label for the error message
     * @param maxLength Maximum allowed number of characters
     * @return null if valid, error message if too long
     */
    public static String maxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            return fieldName + " must be " + maxLength + " characters or fewer.";
        }
        return null;
    }

    // ─── Email ────────────────────────────────────────────────────────────────

    /**
     * Validates that the email has a basic valid format (contains "@" and ".").
     *
     * @param email The email address to check
     * @return null if valid, error message if invalid
     */
    public static String validateEmail(String email) {
        String emptyCheck = requireNonEmpty(email, "Email");
        if (emptyCheck != null) return emptyCheck;

        if (!email.contains("@") || !email.contains(".")) {
            return "Email address is not valid. It must contain '@' and '.'.";
        }
        return null;
    }

    // ─── Password ─────────────────────────────────────────────────────────────

    /**
     * Validates that the password meets minimum length requirements.
     *
     * @param password The password string to check
     * @return null if valid, error message if too short
     */
    public static String validatePassword(String password) {
        String emptyCheck = requireNonEmpty(password, "Password");
        if (emptyCheck != null) return emptyCheck;

        if (password.length() < Constants.MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + Constants.MIN_PASSWORD_LENGTH + " characters.";
        }
        return null;
    }

    /**
     * Validates that two password strings match (used during registration).
     *
     * @param password        The original password
     * @param confirmPassword The confirmation password
     * @return null if they match, error message if they don't
     */
    public static String passwordsMatch(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        return null;
    }

    // ─── Name ─────────────────────────────────────────────────────────────────

    /**
     * Validates a user's display name.
     * Must be non-empty and within the max allowed length.
     *
     * @param name The name string to validate
     * @return null if valid, error message if invalid
     */
    public static String validateName(String name) {
        String emptyCheck = requireNonEmpty(name, "Name");
        if (emptyCheck != null) return emptyCheck;

        return maxLength(name, "Name", Constants.MAX_NAME_LENGTH);
    }

    // ─── Skill Name ───────────────────────────────────────────────────────────

    /**
     * Validates a skill name.
     * Must be non-empty and must not contain the pipe "|" character
     * (which is the file delimiter and would corrupt saved data).
     *
     * @param skillName The skill name to validate
     * @return null if valid, error message if invalid
     */
    public static String validateSkillName(String skillName) {
        String emptyCheck = requireNonEmpty(skillName, "Skill name");
        if (emptyCheck != null) return emptyCheck;

        if (skillName.contains(Constants.FIELD_DELIMITER)) {
            return "Skill name must not contain the '|' character.";
        }
        return null;
    }

    // ─── Rating Score ─────────────────────────────────────────────────────────

    /**
     * Validates that a rating score is between 1 and 5.
     *
     * @param score The score integer to validate
     * @return null if valid, error message if out of range
     */
    public static String validateScore(int score) {
        if (score < Constants.MIN_RATING_SCORE || score > Constants.MAX_RATING_SCORE) {
            return "Rating score must be between "
                    + Constants.MIN_RATING_SCORE + " and "
                    + Constants.MAX_RATING_SCORE + ".";
        }
        return null;
    }

    // ─── Private Constructor ──────────────────────────────────────────────────

    private Validator() {
        // Not instantiable - all methods are static
    }
}
