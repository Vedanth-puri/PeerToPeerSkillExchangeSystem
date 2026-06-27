package model;

/**
 * Represents an active or completed skill exchange session.
 * A Session is created when a SkillRequest is accepted.
 * It tracks the teacher, learner, skill being exchanged, and completion status.
 */
public class Session {

    // ─── Status Constants ─────────────────────────────────────────────────────

    public static final String STATUS_ONGOING   = "ONGOING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    // ─── Fields ───────────────────────────────────────────────────────────────

    private String sessionId;    // Unique ID, e.g. "SS001"
    private String requestId;    // The SkillRequest this session was created from
    private String teacherId;    // UserId of the user teaching the skill
    private String learnerId;    // UserId of the user learning the skill
    private String skillName;    // The skill being exchanged
    private String status;       // ONGOING or COMPLETED

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a new Session from an accepted SkillRequest.
     * Status starts as ONGOING.
     *
     * @param sessionId  Unique identifier for this session
     * @param requestId  ID of the request that triggered this session
     * @param teacherId  UserId of the skill provider (receiver of the request)
     * @param learnerId  UserId of the skill learner (sender of the request)
     * @param skillName  The skill being taught/learned
     */
    public Session(String sessionId, String requestId,
                   String teacherId, String learnerId, String skillName) {
        this.sessionId  = sessionId;
        this.requestId  = requestId;
        this.teacherId  = teacherId;
        this.learnerId  = learnerId;
        this.skillName  = skillName;
        this.status     = STATUS_ONGOING;   // Always starts as ONGOING
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String getSessionId()  { return sessionId; }
    public String getRequestId()  { return requestId; }
    public String getTeacherId()  { return teacherId; }
    public String getLearnerId()  { return learnerId; }
    public String getSkillName()  { return skillName; }
    public String getStatus()     { return status; }

    // ─── Status Transition ────────────────────────────────────────────────────

    /**
     * Marks this session as completed.
     * Called by either the teacher or learner after the session is done.
     */
    public void markCompleted() {
        this.status = STATUS_COMPLETED;
    }

    /** Returns true if the session has been completed. */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(this.status);
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Session{" +
                "id='" + sessionId + '\'' +
                ", skill='" + skillName + '\'' +
                ", teacher='" + teacherId + '\'' +
                ", learner='" + learnerId + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
