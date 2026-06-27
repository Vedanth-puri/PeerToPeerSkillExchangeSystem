package service;

import model.User;
import storage.FileManager;
import util.ApplicationData;
import util.Constants;
import util.Validator;

import java.util.ArrayList;

/**
 * Handles all business logic related to User accounts.
 * Covers registration, login, profile editing, and user lookup.
 *
 * Every method that changes data also saves to file immediately,
 * so the text file always reflects the current in-memory state.
 */
public class UserService {

    // Reference to the singleton that holds all in-memory data
    private ApplicationData appData;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public UserService() {
        this.appData = ApplicationData.getInstance();
    }

    // ─── Registration ─────────────────────────────────────────────────────────

    /**
     * Registers a new user in the system.
     *
     * Steps:
     *   1. Validate all input fields
     *   2. Check that the email is not already taken
     *   3. Create a new User object and add it to the in-memory list
     *   4. Save all users back to users.txt
     *
     * @param name     Full name of the user
     * @param email    Email address (used as login username)
     * @param password Plain-text password
     * @param bio      Short self-description (can be empty)
     * @return null if registration succeeded, error message if it failed
     */
    public String register(String name, String email, String password, String bio) {

        // Step 1: Validate inputs
        String nameError = Validator.validateName(name);
        if (nameError != null) return nameError;

        String emailError = Validator.validateEmail(email);
        if (emailError != null) return emailError;

        String passwordError = Validator.validatePassword(password);
        if (passwordError != null) return passwordError;

        String bioError = Validator.maxLength(bio, "Bio", Constants.MAX_BIO_LENGTH);
        if (bioError != null) return bioError;

        // Step 2: Check for duplicate email
        if (appData.findUserByEmail(email) != null) {
            return "An account with this email already exists.";
        }

        // Step 3: Create the user and add to list
        String newId = appData.generateUserId();
        User newUser = new User(newId, name.trim(), email.trim(), password, bio.trim());
        appData.getUsers().add(newUser);

        // Step 4: Persist to file
        saveUsersToFile();

        return null;  // null means success
    }

    // ─── Login ────────────────────────────────────────────────────────────────

    /**
     * Authenticates a user by email and password.
     * If successful, sets the logged-in user in ApplicationData.
     *
     * @param email    The email entered at the login screen
     * @param password The password entered at the login screen
     * @return null if login succeeded, error message if it failed
     */
    public String login(String email, String password) {

        String emailError = Validator.requireNonEmpty(email, "Email");
        if (emailError != null) return emailError;

        String passwordError = Validator.requireNonEmpty(password, "Password");
        if (passwordError != null) return passwordError;

        // Find the user by email
        User found = appData.findUserByEmail(email);

        if (found == null) {
            return "No account found with this email address.";
        }

        if (!found.getPassword().equals(password)) {
            return "Incorrect password.";
        }

        // Set as the currently logged-in user
        appData.setCurrentUser(found);
        return null;
    }

    // ─── Logout ───────────────────────────────────────────────────────────────

    /**
     * Logs out the currently logged-in user.
     * Clears the currentUser reference in ApplicationData.
     */
    public void logout() {
        appData.logout();
    }

    // ─── Edit Profile ─────────────────────────────────────────────────────────

    /**
     * Updates the name and bio of the currently logged-in user.
     *
     * @param newName The updated display name
     * @param newBio  The updated bio text
     * @return null if update succeeded, error message if validation failed
     */
    public String editProfile(String newName, String newBio) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) {
            return "No user is logged in.";
        }

        String nameError = Validator.validateName(newName);
        if (nameError != null) return nameError;

        String bioError = Validator.maxLength(newBio, "Bio", Constants.MAX_BIO_LENGTH);
        if (bioError != null) return bioError;

        currentUser.setName(newName.trim());
        currentUser.setBio(newBio.trim());

        saveUsersToFile();
        return null;
    }

    /**
     * Changes the password of the currently logged-in user.
     *
     * @param currentPassword The user's existing password (for verification)
     * @param newPassword     The new password to set
     * @param confirmPassword Must match newPassword
     * @return null if update succeeded, error message otherwise
     */
    public String changePassword(String currentPassword, String newPassword, String confirmPassword) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        if (!currentUser.getPassword().equals(currentPassword)) {
            return "Current password is incorrect.";
        }

        String passwordError = Validator.validatePassword(newPassword);
        if (passwordError != null) return passwordError;

        String matchError = Validator.passwordsMatch(newPassword, confirmPassword);
        if (matchError != null) return matchError;

        currentUser.setPassword(newPassword);
        saveUsersToFile();
        return null;
    }

    // ─── User Lookup ──────────────────────────────────────────────────────────

    /**
     * Returns all users whose "skills to teach" list contains the given skill.
     * Search is case-insensitive.
     *
     * @param skillName The skill to search for
     * @return ArrayList of Users who can teach this skill
     */
    public ArrayList<User> searchBySkill(String skillName) {
        ArrayList<User> results = new ArrayList<>();
        String query = skillName.trim().toLowerCase();

        for (User user : appData.getUsers()) {
            for (String s : user.getSkillsToTeach()) {
                if (s.toLowerCase().contains(query)) {
                    results.add(user);
                    break;  // Don't add the same user twice
                }
            }
        }

        return results;
    }

    /**
     * Returns all registered users except the currently logged-in user.
     * Used to display the full user directory.
     *
     * @return ArrayList of all other users
     */
    public ArrayList<User> getAllOtherUsers() {
        ArrayList<User> others = new ArrayList<>();
        User current = appData.getCurrentUser();

        for (User user : appData.getUsers()) {
            if (!user.getUserId().equals(current.getUserId())) {
                others.add(user);
            }
        }

        return others;
    }

    // ─── File Persistence ─────────────────────────────────────────────────────

    /**
     * Serializes all User objects to text and writes them to users.txt.
     * Format per line:
     *   userId|name|email|password|bio|teach:s1,s2|learn:sA,sB
     */
    public void saveUsersToFile() {
        ArrayList<String> lines = new ArrayList<>();

        for (User user : appData.getUsers()) {
            String teachSkills = String.join(Constants.LIST_DELIMITER, user.getSkillsToTeach());
            String learnSkills = String.join(Constants.LIST_DELIMITER, user.getSkillsToLearn());

            String line = user.getUserId()
                    + Constants.FIELD_DELIMITER + user.getName()
                    + Constants.FIELD_DELIMITER + user.getEmail()
                    + Constants.FIELD_DELIMITER + user.getPassword()
                    + Constants.FIELD_DELIMITER + user.getBio()
                    + Constants.FIELD_DELIMITER + "teach:" + teachSkills
                    + Constants.FIELD_DELIMITER + "learn:" + learnSkills;

            lines.add(line);
        }

        FileManager.writeLines(Constants.USERS_FILE, lines);
    }
}
