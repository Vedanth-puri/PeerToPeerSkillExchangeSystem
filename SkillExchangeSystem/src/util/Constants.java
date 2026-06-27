package util;

/**
 * Central place for all fixed values used across the application.
 * Using constants avoids "magic strings" scattered through the code.
 * To change a file path or delimiter, you only need to edit it here.
 */
public class Constants {

    // ─── File Paths ───────────────────────────────────────────────────────────
    // All data files are stored in the "data/" folder relative to the project root.

    public static final String DATA_FOLDER        = "data/";
    public static final String USERS_FILE         = DATA_FOLDER + "users.txt";
    public static final String SKILLS_FILE        = DATA_FOLDER + "skills.txt";
    public static final String REQUESTS_FILE      = DATA_FOLDER + "requests.txt";
    public static final String RATINGS_FILE       = DATA_FOLDER + "ratings.txt";
    public static final String SESSIONS_FILE      = DATA_FOLDER + "sessions.txt";

    // ─── File Format ──────────────────────────────────────────────────────────
    // Fields within one record are separated by a pipe "|"
    // Multiple values inside a field (e.g. skill lists) are separated by a comma ","

    public static final String FIELD_DELIMITER    = "|";
    public static final String LIST_DELIMITER     = ",";

    // Regex-safe version of "|" used when splitting lines with String.split()
    public static final String FIELD_SPLIT_REGEX  = "\\|";

    // ─── ID Prefixes ──────────────────────────────────────────────────────────
    // Each entity type gets its own prefix so IDs are human-readable.

    public static final String USER_ID_PREFIX     = "U";
    public static final String SKILL_ID_PREFIX    = "SK";
    public static final String REQUEST_ID_PREFIX  = "RQ";
    public static final String SESSION_ID_PREFIX  = "SS";
    public static final String RATING_ID_PREFIX   = "RT";

    // ─── Validation Rules ─────────────────────────────────────────────────────

    public static final int    MIN_PASSWORD_LENGTH = 6;
    public static final int    MAX_NAME_LENGTH     = 50;
    public static final int    MAX_BIO_LENGTH      = 200;
    public static final int    MIN_RATING_SCORE    = 1;
    public static final int    MAX_RATING_SCORE    = 5;

    // ─── UI Labels ────────────────────────────────────────────────────────────

    public static final String APP_TITLE           = "Peer-to-Peer Skill Exchange System";
    public static final String APP_VERSION         = "v1.0";

    // ─── Private Constructor ──────────────────────────────────────────────────
    // Prevents anyone from creating an instance of this class.
    // Constants classes should never be instantiated.

    private Constants() {
        // Not instantiable
    }
}
