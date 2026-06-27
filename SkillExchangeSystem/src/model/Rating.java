package model;

/**
 * Represents a rating and feedback given by one user to another
 * after a completed Session.
 * Score is between 1 (poor) and 5 (excellent).
 */
public class Rating {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private String ratingId;   // Unique ID, e.g. "RT001"
    private String raterId;    // UserId of the person giving the rating
    private String rateeId;    // UserId of the person receiving the rating
    private String sessionId;  // The session this rating is tied to
    private int    score;      // Rating score: 1 to 5
    private String feedback;   // Optional written comment

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Creates a new Rating for a completed session.
     *
     * @param ratingId  Unique identifier for this rating
     * @param raterId   UserId of the reviewer
     * @param rateeId   UserId of the person being reviewed
     * @param sessionId ID of the session this rating belongs to
     * @param score     Integer score from 1 to 5
     * @param feedback  Written feedback (can be empty but not null)
     */
    public Rating(String ratingId, String raterId, String rateeId,
                  String sessionId, int score, String feedback) {
        this.ratingId  = ratingId;
        this.raterId   = raterId;
        this.rateeId   = rateeId;
        this.sessionId = sessionId;
        this.score     = clampScore(score);   // Ensure score stays in 1-5 range
        this.feedback  = feedback;
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String getRatingId()  { return ratingId; }
    public String getRaterId()   { return raterId; }
    public String getRateeId()   { return rateeId; }
    public String getSessionId() { return sessionId; }
    public int    getScore()     { return score; }
    public String getFeedback()  { return feedback; }

    // ─── Setter ───────────────────────────────────────────────────────────────

    /** Updates the feedback text. */
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Clamps the score so it always stays between 1 and 5.
     * Prevents invalid data from being stored.
     *
     * @param score Raw score input
     * @return      Clamped score between 1 and 5
     */
    private int clampScore(int score) {
        if (score < 1) return 1;
        if (score > 5) return 5;
        return score;
    }

    /**
     * Returns a star representation of the score.
     * e.g. score 4 -> "4/5"
     */
    public String getStarDisplay() {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            stars.append(i <= score ? "★" : "☆");
        }
        return stars.toString();
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Rating{" +
                "id='" + ratingId + '\'' +
                ", from='" + raterId + '\'' +
                ", to='" + rateeId + '\'' +
                ", session='" + sessionId + '\'' +
                ", score=" + score + "/5" +
                ", feedback='" + feedback + '\'' +
                '}';
    }
}
