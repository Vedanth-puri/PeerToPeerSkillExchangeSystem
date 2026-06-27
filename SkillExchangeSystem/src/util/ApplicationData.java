package util;

import model.*;
import storage.FileManager;

import java.util.ArrayList;

/**
 * Singleton class that holds ALL in-memory data for the application.
 *
 * WHY SINGLETON?
 * Every screen (panel) and service needs access to the same lists of users,
 * skills, requests, sessions, and ratings. Using a singleton ensures there is
 * exactly one copy of each list — no duplicates, no out-of-sync data.
 *
 * HOW TO USE:
 *   ApplicationData data = ApplicationData.getInstance();
 *   data.getUsers();              // get the list of all users
 *   data.setCurrentUser(user);    // set who is logged in
 *
 * The data is loaded from text files on first access (lazy initialization).
 */
public class ApplicationData {

    // ─── Singleton Setup ──────────────────────────────────────────────────────

    /** The single instance of this class. */
    private static ApplicationData instance = null;

    /**
     * Returns the one and only ApplicationData instance.
     * Creates it on first call, then reuses it every time after.
     */
    public static ApplicationData getInstance() {
        if (instance == null) {
            instance = new ApplicationData();
        }
        return instance;
    }

    // ─── In-Memory Data Lists ─────────────────────────────────────────────────

    private ArrayList<User>         users;      // All registered users
    private ArrayList<Skill>        skills;     // All skills added by users
    private ArrayList<SkillRequest> requests;   // All exchange requests
    private ArrayList<Session>      sessions;   // All exchange sessions
    private ArrayList<Rating>       ratings;    // All ratings/feedback

    // ─── Session State ────────────────────────────────────────────────────────

    /** The user who is currently logged in. Null if no one is logged in. */
    private User currentUser;

    // ─── ID Counters ──────────────────────────────────────────────────────────
    // Each counter tracks how many of each entity exist, so new IDs are unique.

    private int userCount;
    private int skillCount;
    private int requestCount;
    private int sessionCount;
    private int ratingCount;

    // ─── Private Constructor ──────────────────────────────────────────────────

    /**
     * Private constructor — called only once by getInstance().
     * Initializes all lists and loads data from files.
     */
    private ApplicationData() {
        users    = new ArrayList<>();
        skills   = new ArrayList<>();
        requests = new ArrayList<>();
        sessions = new ArrayList<>();
        ratings  = new ArrayList<>();

        currentUser  = null;
        userCount    = 0;
        skillCount   = 0;
        requestCount = 0;
        sessionCount = 0;
        ratingCount  = 0;

        loadAllData();
    }

    // ─── Data Loading ─────────────────────────────────────────────────────────

    /**
     * Loads all data from text files into the in-memory lists.
     * Called once when the application starts.
     * Each line in a file represents one record.
     */
    private void loadAllData() {
        loadUsers();
        loadSkills();
        loadRequests();
        loadSessions();
        loadRatings();
    }

    /** Parses users.txt and populates the users list. */
    private void loadUsers() {
        ArrayList<String> lines = FileManager.readLines(Constants.USERS_FILE);

        for (String line : lines) {
            // Format: userId|name|email|password|bio|teach:s1,s2|learn:sA,sB
            String[] parts = line.split(Constants.FIELD_SPLIT_REGEX, -1);

            if (parts.length < 7) continue;   // Skip malformed lines

            String userId   = parts[0].trim();
            String name     = parts[1].trim();
            String email    = parts[2].trim();
            String password = parts[3].trim();
            String bio      = parts[4].trim();

            // Parse skills to teach (stored as "teach:skill1,skill2")
            String teachRaw = parts[5].replace("teach:", "").trim();
            // Parse skills to learn (stored as "learn:skillA,skillB")
            String learnRaw = parts[6].replace("learn:", "").trim();

            User user = new User(userId, name, email, password, bio);

            if (!teachRaw.isEmpty()) {
                for (String skill : teachRaw.split(Constants.LIST_DELIMITER)) {
                    user.addSkillToTeach(skill.trim());
                }
            }

            if (!learnRaw.isEmpty()) {
                for (String skill : learnRaw.split(Constants.LIST_DELIMITER)) {
                    user.addSkillToLearn(skill.trim());
                }
            }

            users.add(user);
            userCount++;
        }
    }

    /** Parses skills.txt and populates the skills list. */
    private void loadSkills() {
        ArrayList<String> lines = FileManager.readLines(Constants.SKILLS_FILE);

        for (String line : lines) {
            // Format: skillId|skillName|category|ownerId
            String[] parts = line.split(Constants.FIELD_SPLIT_REGEX, -1);

            if (parts.length < 4) continue;

            skills.add(new Skill(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim()
            ));
            skillCount++;
        }
    }

    /** Parses requests.txt and populates the requests list. */
    private void loadRequests() {
        ArrayList<String> lines = FileManager.readLines(Constants.REQUESTS_FILE);

        for (String line : lines) {
            // Format: requestId|senderId|receiverId|skillName|status|message
            String[] parts = line.split(Constants.FIELD_SPLIT_REGEX, -1);

            if (parts.length < 6) continue;

            SkillRequest req = new SkillRequest(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[5].trim()
            );

            // Restore the saved status (PENDING / ACCEPTED / REJECTED)
            String savedStatus = parts[4].trim();
            if (SkillRequest.STATUS_ACCEPTED.equals(savedStatus)) {
                req.accept();
            } else if (SkillRequest.STATUS_REJECTED.equals(savedStatus)) {
                req.reject();
            }

            requests.add(req);
            requestCount++;
        }
    }

    /** Parses sessions.txt and populates the sessions list. */
    private void loadSessions() {
        ArrayList<String> lines = FileManager.readLines(Constants.SESSIONS_FILE);

        for (String line : lines) {
            // Format: sessionId|requestId|teacherId|learnerId|skillName|status
            String[] parts = line.split(Constants.FIELD_SPLIT_REGEX, -1);

            if (parts.length < 6) continue;

            Session session = new Session(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim()
            );

            if (Session.STATUS_COMPLETED.equals(parts[5].trim())) {
                session.markCompleted();
            }

            sessions.add(session);
            sessionCount++;
        }
    }

    /** Parses ratings.txt and populates the ratings list. */
    private void loadRatings() {
        ArrayList<String> lines = FileManager.readLines(Constants.RATINGS_FILE);

        for (String line : lines) {
            // Format: ratingId|raterId|rateeId|sessionId|score|feedback
            String[] parts = line.split(Constants.FIELD_SPLIT_REGEX, -1);

            if (parts.length < 6) continue;

            int score = 0;
            try {
                score = Integer.parseInt(parts[4].trim());
            } catch (NumberFormatException e) {
                score = 1;   // Default to 1 if score is corrupted
            }

            ratings.add(new Rating(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    score,
                    parts[5].trim()
            ));
            ratingCount++;
        }
    }

    // ─── Getters for Lists ────────────────────────────────────────────────────

    public ArrayList<User>         getUsers()    { return users; }
    public ArrayList<Skill>        getSkills()   { return skills; }
    public ArrayList<SkillRequest> getRequests() { return requests; }
    public ArrayList<Session>      getSessions() { return sessions; }
    public ArrayList<Rating>       getRatings()  { return ratings; }

    // ─── Current User ─────────────────────────────────────────────────────────

    public User getCurrentUser()              { return currentUser; }
    public void setCurrentUser(User user)     { this.currentUser = user; }

    /** Logs out the current user by clearing the reference. */
    public void logout()                      { this.currentUser = null; }

    // ─── Unique ID Generators ─────────────────────────────────────────────────
    // Each method increments a counter and returns a padded, prefixed ID string.
    // e.g. generateUserId() -> "U001", then "U002", etc.

    public String generateUserId() {
        userCount++;
        return Constants.USER_ID_PREFIX + String.format("%03d", userCount);
    }

    public String generateSkillId() {
        skillCount++;
        return Constants.SKILL_ID_PREFIX + String.format("%03d", skillCount);
    }

    public String generateRequestId() {
        requestCount++;
        return Constants.REQUEST_ID_PREFIX + String.format("%03d", requestCount);
    }

    public String generateSessionId() {
        sessionCount++;
        return Constants.SESSION_ID_PREFIX + String.format("%03d", sessionCount);
    }

    public String generateRatingId() {
        ratingCount++;
        return Constants.RATING_ID_PREFIX + String.format("%03d", ratingCount);
    }

    // ─── Convenience Lookup ───────────────────────────────────────────────────

    /**
     * Finds and returns a User by their unique ID.
     * Returns null if no user with that ID exists.
     *
     * @param userId The ID to search for
     * @return The matching User, or null
     */
    public User findUserById(String userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Finds and returns a User by their email address.
     * Used during login to locate the account.
     *
     * @param email The email to search for
     * @return The matching User, or null
     */
    public User findUserByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }
}
