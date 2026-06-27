package service;

import model.Skill;
import model.User;
import storage.FileManager;
import util.ApplicationData;
import util.Constants;
import util.Validator;

import java.util.ArrayList;

/**
 * Handles all business logic for managing Skills.
 * A user can add/remove skills they want to teach or learn.
 * Skills are stored both inside the User object (for quick access)
 * and as separate Skill records in skills.txt (for system-wide search).
 */
public class SkillService {

    private ApplicationData appData;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public SkillService() {
        this.appData = ApplicationData.getInstance();
    }

    // ─── Add Skill to Teach ───────────────────────────────────────────────────

    /**
     * Adds a skill to the current user's "skills to teach" list.
     * Also creates a Skill record in the global skills list.
     *
     * @param skillName Name of the skill
     * @param category  Category of the skill (e.g. "Technology")
     * @return null if successful, error message otherwise
     */
    public String addSkillToTeach(String skillName, String category) {

        String error = Validator.validateSkillName(skillName);
        if (error != null) return error;

        String catError = Validator.requireNonEmpty(category, "Category");
        if (catError != null) return catError;

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        // Check if user already teaches this skill
        for (String existing : currentUser.getSkillsToTeach()) {
            if (existing.equalsIgnoreCase(skillName.trim())) {
                return "You have already added '" + skillName + "' to your teach list.";
            }
        }

        // Add to User's teach list
        currentUser.addSkillToTeach(skillName.trim());

        // Create a global Skill record
        String skillId = appData.generateSkillId();
        Skill skill = new Skill(skillId, skillName.trim(), category.trim(), currentUser.getUserId());
        appData.getSkills().add(skill);

        // Persist both files
        saveSkillsToFile();
        saveUsersToFile();

        return null;
    }

    // ─── Remove Skill from Teach ──────────────────────────────────────────────

    /**
     * Removes a skill from the current user's "skills to teach" list.
     * Also removes the matching Skill record from the global list.
     *
     * @param skillName The skill to remove
     * @return null if successful, error message otherwise
     */
    public String removeSkillToTeach(String skillName) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        if (!currentUser.getSkillsToTeach().contains(skillName)) {
            return "Skill '" + skillName + "' is not in your teach list.";
        }

        // Remove from User's teach list
        currentUser.removeSkillToTeach(skillName);

        // Remove matching Skill record from global list
        appData.getSkills().removeIf(skill ->
                skill.getOwnerId().equals(currentUser.getUserId())
                && skill.getSkillName().equalsIgnoreCase(skillName));

        saveSkillsToFile();
        saveUsersToFile();
        return null;
    }

    // ─── Add Skill to Learn ───────────────────────────────────────────────────

    /**
     * Adds a skill to the current user's "skills to learn" list.
     * Unlike teach skills, learn skills don't create a separate Skill record.
     *
     * @param skillName The skill the user wants to learn
     * @return null if successful, error message otherwise
     */
    public String addSkillToLearn(String skillName) {

        String error = Validator.validateSkillName(skillName);
        if (error != null) return error;

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        for (String existing : currentUser.getSkillsToLearn()) {
            if (existing.equalsIgnoreCase(skillName.trim())) {
                return "You have already added '" + skillName + "' to your learn list.";
            }
        }

        currentUser.addSkillToLearn(skillName.trim());
        saveUsersToFile();
        return null;
    }

    // ─── Remove Skill from Learn ──────────────────────────────────────────────

    /**
     * Removes a skill from the current user's "skills to learn" list.
     *
     * @param skillName The skill to remove
     * @return null if successful, error message otherwise
     */
    public String removeSkillToLearn(String skillName) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        if (!currentUser.getSkillsToLearn().contains(skillName)) {
            return "Skill '" + skillName + "' is not in your learn list.";
        }

        currentUser.removeSkillToLearn(skillName);
        saveUsersToFile();
        return null;
    }

    // ─── Lookup ───────────────────────────────────────────────────────────────

    /**
     * Returns all Skill records owned by the currently logged-in user.
     *
     * @return ArrayList of Skill objects the current user teaches
     */
    public ArrayList<Skill> getCurrentUserSkills() {
        ArrayList<Skill> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (Skill skill : appData.getSkills()) {
            if (skill.getOwnerId().equals(currentUser.getUserId())) {
                result.add(skill);
            }
        }

        return result;
    }

    /**
     * Returns all distinct skill categories found in the system.
     * Useful for populating a category dropdown in the UI.
     *
     * @return ArrayList of unique category names
     */
    public ArrayList<String> getAllCategories() {
        ArrayList<String> categories = new ArrayList<>();

        for (Skill skill : appData.getSkills()) {
            if (!categories.contains(skill.getCategory())) {
                categories.add(skill.getCategory());
            }
        }

        return categories;
    }

    // ─── File Persistence ─────────────────────────────────────────────────────

    /**
     * Serializes all Skill objects to text and writes to skills.txt.
     * Format: skillId|skillName|category|ownerId
     */
    private void saveSkillsToFile() {
        ArrayList<String> lines = new ArrayList<>();

        for (Skill skill : appData.getSkills()) {
            String line = skill.getSkillId()
                    + Constants.FIELD_DELIMITER + skill.getSkillName()
                    + Constants.FIELD_DELIMITER + skill.getCategory()
                    + Constants.FIELD_DELIMITER + skill.getOwnerId();
            lines.add(line);
        }

        FileManager.writeLines(Constants.SKILLS_FILE, lines);
    }

    /**
     * Serializes all User objects to text and writes to users.txt.
     * Called after any skill list change, since skill names are embedded in user records.
     */
    private void saveUsersToFile() {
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
