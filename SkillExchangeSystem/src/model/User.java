package model;

import java.util.ArrayList;

/**
 * Represents a registered user in the Skill Exchange System.
 * Each user can teach skills and learn skills.
 */
public class User {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private String userId;           // Unique ID, e.g. "U001"
    private String name;             // Full name
    private String email;            // Login email (must be unique)
    private String password;         // Plain-text password (simple storage)
    private String bio;              // Short self-description

    private ArrayList<String> skillsToTeach;  // Skills this user can teach
    private ArrayList<String> skillsToLearn;  // Skills this user wants to learn

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a new User with all required fields.
     *
     * @param userId   Unique identifier
     * @param name     Full name of the user
     * @param email    Email address used for login
     * @param password Password for authentication
     * @param bio      Short description about the user
     */
    public User(String userId, String name, String email, String password, String bio) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.bio = bio;
        this.skillsToTeach = new ArrayList<>();
        this.skillsToLearn = new ArrayList<>();
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String getUserId()                     { return userId; }
    public String getName()                       { return name; }
    public String getEmail()                      { return email; }
    public String getPassword()                   { return password; }
    public String getBio()                        { return bio; }
    public ArrayList<String> getSkillsToTeach()   { return skillsToTeach; }
    public ArrayList<String> getSkillsToLearn()   { return skillsToLearn; }

    // ─── Setters ──────────────────────────────────────────────────────────────

    public void setName(String name)              { this.name = name; }
    public void setPassword(String password)      { this.password = password; }
    public void setBio(String bio)                { this.bio = bio; }

    // ─── Skill Management ─────────────────────────────────────────────────────

    /** Adds a skill to the teach list if not already present. */
    public void addSkillToTeach(String skill) {
        if (!skillsToTeach.contains(skill)) {
            skillsToTeach.add(skill);
        }
    }

    /** Removes a skill from the teach list. */
    public void removeSkillToTeach(String skill) {
        skillsToTeach.remove(skill);
    }

    /** Adds a skill to the learn list if not already present. */
    public void addSkillToLearn(String skill) {
        if (!skillsToLearn.contains(skill)) {
            skillsToLearn.add(skill);
        }
    }

    /** Removes a skill from the learn list. */
    public void removeSkillToLearn(String skill) {
        skillsToLearn.remove(skill);
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    /**
     * Returns a readable summary of this user.
     * Used for display in search results.
     */
    @Override
    public String toString() {
        return "User{" +
                "id='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", teaches=" + skillsToTeach +
                ", learns=" + skillsToLearn +
                '}';
    }
}
