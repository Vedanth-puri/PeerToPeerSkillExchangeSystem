package model;

/**
 * Represents a skill exchange request sent from one user to another.
 * A request moves through states: PENDING → ACCEPTED or REJECTED.
 */
public class SkillRequest {

    // ─── Status Constants ─────────────────────────────────────────────────────

    public static final String STATUS_PENDING  = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_REJECTED = "REJECTED";

    // ─── Fields ───────────────────────────────────────────────────────────────

    private String requestId;    // Unique ID, e.g. "RQ001"
    private String senderId;     // UserId of the user who sent the request
    private String receiverId;   // UserId of the user who received the request
    private String skillName;    // The specific skill being requested
    private String status;       // PENDING, ACCEPTED, or REJECTED
    private String message;      // Optional message from the sender

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a new SkillRequest with PENDING status.
     *
     * @param requestId  Unique identifier for this request
     * @param senderId   UserId of the requester
     * @param receiverId UserId of the skill owner being requested
     * @param skillName  The skill the sender wants to learn
     * @param message    An optional introductory message
     */
    public SkillRequest(String requestId, String senderId, String receiverId,
                        String skillName, String message) {
        this.requestId  = requestId;
        this.senderId   = senderId;
        this.receiverId = receiverId;
        this.skillName  = skillName;
        this.message    = message;
        this.status     = STATUS_PENDING;   // Always starts as PENDING
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String getRequestId()   { return requestId; }
    public String getSenderId()    { return senderId; }
    public String getReceiverId()  { return receiverId; }
    public String getSkillName()   { return skillName; }
    public String getStatus()      { return status; }
    public String getMessage()     { return message; }

    // ─── Status Transitions ───────────────────────────────────────────────────

    /** The receiver accepts the request. Status becomes ACCEPTED. */
    public void accept() {
        this.status = STATUS_ACCEPTED;
    }

    /** The receiver rejects the request. Status becomes REJECTED. */
    public void reject() {
        this.status = STATUS_REJECTED;
    }

    /** Checks if this request is still waiting for a response. */
    public boolean isPending() {
        return STATUS_PENDING.equals(this.status);
    }

    /** Checks if this request has been accepted. */
    public boolean isAccepted() {
        return STATUS_ACCEPTED.equals(this.status);
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "SkillRequest{" +
                "id='" + requestId + '\'' +
                ", from='" + senderId + '\'' +
                ", to='" + receiverId + '\'' +
                ", skill='" + skillName + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
