package model;

/**
 * Represents a skill that a user has listed in the system.
 * A skill belongs to one user (the owner) and has a category.
 */
public class Skill {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private String skillId;      // Unique ID, e.g. "SK001"
    private String skillName;    // e.g. "Python Programming"
    private String category;     // e.g. "Technology", "Music", "Language"
    private String ownerId;      // The userId of the user who owns this skill

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a new Skill entry.
     *
     * @param skillId   Unique identifier for this skill record
     * @param skillName Display name of the skill
     * @param category  Broad category this skill belongs to
     * @param ownerId   UserId of the user who added this skill
     */
    public Skill(String skillId, String skillName, String category, String ownerId) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
        this.ownerId = ownerId;
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String getSkillId()   { return skillId; }
    public String getSkillName() { return skillName; }
    public String getCategory()  { return category; }
    public String getOwnerId()   { return ownerId; }

    // ─── Setters ──────────────────────────────────────────────────────────────

    public void setSkillName(String skillName) { this.skillName = skillName; }
    public void setCategory(String category)   { this.category = category; }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Skill{" +
                "id='" + skillId + '\'' +
                ", name='" + skillName + '\'' +
                ", category='" + category + '\'' +
                ", ownerId='" + ownerId + '\'' +
                '}';
    }
}
