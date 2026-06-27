package service;

import model.Rating;
import model.Session;
import model.User;
import storage.FileManager;
import util.ApplicationData;
import util.Constants;
import util.Validator;

import java.util.ArrayList;

/**
 * Handles all business logic for Ratings and Feedback.
 * A user can only rate someone after a shared session is completed.
 * Each user can rate the other participant exactly once per session.
 */
public class RatingService {

    private ApplicationData appData;
    private SessionService  sessionService;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public RatingService() {
        this.appData        = ApplicationData.getInstance();
        this.sessionService = new SessionService();
    }

    // ─── Submit Rating ────────────────────────────────────────────────────────

    /**
     * Submits a rating and feedback from the current user for a completed session.
     *
     * Rules:
     *   - The session must be COMPLETED
     *   - The rater must be a participant in the session
     *   - Each user can submit only one rating per session
     *   - Score must be between 1 and 5
     *
     * @param sessionId The ID of the completed session
     * @param score     Rating score from 1 (poor) to 5 (excellent)
     * @param feedback  Written feedback (optional, can be empty)
     * @return null if successful, error message otherwise
     */
    public String submitRating(String sessionId, int score, String feedback) {

        User rater = appData.getCurrentUser();
        if (rater == null) return "No user is logged in.";

        // Validate score
        String scoreError = Validator.validateScore(score);
        if (scoreError != null) return scoreError;

        // Find the session
        Session session = sessionService.findSessionById(sessionId);
        if (session == null) return "Session not found.";

        // Session must be completed
        if (!session.isCompleted()) {
            return "You can only rate after the session has been marked as completed.";
        }

        // Determine who the rater is in this session, and who the ratee is
        String rateeId;
        if (rater.getUserId().equals(session.getLearnerId())) {
            rateeId = session.getTeacherId();   // Learner rates the teacher
        } else if (rater.getUserId().equals(session.getTeacherId())) {
            rateeId = session.getLearnerId();   // Teacher rates the learner
        } else {
            return "You are not a participant in this session.";
        }

        // Check for duplicate rating (one per rater per session)
        for (Rating r : appData.getRatings()) {
            if (r.getSessionId().equals(sessionId)
                    && r.getRaterId().equals(rater.getUserId())) {
                return "You have already submitted a rating for this session.";
            }
        }

        // Create and save the rating
        String ratingId = appData.generateRatingId();
        String fb = (feedback == null) ? "" : feedback.trim();
        Rating rating = new Rating(ratingId, rater.getUserId(), rateeId, sessionId, score, fb);
        appData.getRatings().add(rating);

        saveRatingsToFile();
        return null;
    }

    // ─── Query Methods ────────────────────────────────────────────────────────

    /**
     * Returns all ratings that the current user has RECEIVED from others.
     * Used on the user's profile or history screen.
     *
     * @return ArrayList of Rating objects received by the current user
     */
    public ArrayList<Rating> getRatingsReceived() {
        ArrayList<Rating> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (Rating rating : appData.getRatings()) {
            if (rating.getRateeId().equals(currentUser.getUserId())) {
                result.add(rating);
            }
        }

        return result;
    }

    /**
     * Returns all ratings that the current user has GIVEN to others.
     *
     * @return ArrayList of Rating objects submitted by the current user
     */
    public ArrayList<Rating> getRatingsGiven() {
        ArrayList<Rating> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (Rating rating : appData.getRatings()) {
            if (rating.getRaterId().equals(currentUser.getUserId())) {
                result.add(rating);
            }
        }

        return result;
    }

    /**
     * Calculates the average rating score for the currently logged-in user.
     * Returns 0.0 if the user has not received any ratings yet.
     *
     * @return Average score as a double, rounded to 1 decimal place
     */
    public double getAverageRating() {
        ArrayList<Rating> received = getRatingsReceived();
        if (received.isEmpty()) return 0.0;

        int total = 0;
        for (Rating r : received) {
            total += r.getScore();
        }

        double avg = (double) total / received.size();
        return Math.round(avg * 10.0) / 10.0;
    }

    /**
     * Calculates the average rating score for any user, given their userId.
     * Used when viewing another user's profile in search results.
     *
     * @param userId The userId whose average rating you want
     * @return Average score as a double, or 0.0 if no ratings exist
     */
    public double getAverageRatingForUser(String userId) {
        ArrayList<Rating> result = new ArrayList<>();

        for (Rating rating : appData.getRatings()) {
            if (rating.getRateeId().equals(userId)) {
                result.add(rating);
            }
        }

        if (result.isEmpty()) return 0.0;

        int total = 0;
        for (Rating r : result) {
            total += r.getScore();
        }

        double avg = (double) total / result.size();
        return Math.round(avg * 10.0) / 10.0;
    }

    /**
     * Checks whether the current user has already rated the other participant
     * for a given session. Used by the UI to show or hide the rating button.
     *
     * @param sessionId The session to check
     * @return true if the current user has already submitted a rating, false otherwise
     */
    public boolean hasAlreadyRated(String sessionId) {
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return false;

        for (Rating r : appData.getRatings()) {
            if (r.getSessionId().equals(sessionId)
                    && r.getRaterId().equals(currentUser.getUserId())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns all ratings received by a specific user (by userId).
     * Used when viewing another user's profile card.
     *
     * @param userId The userId whose received ratings you want
     * @return ArrayList of Rating objects received by that user
     */
    public ArrayList<Rating> getRatingsForUser(String userId) {
        ArrayList<Rating> result = new ArrayList<>();

        for (Rating rating : appData.getRatings()) {
            if (rating.getRateeId().equals(userId)) {
                result.add(rating);
            }
        }

        return result;
    }

    // ─── File Persistence ─────────────────────────────────────────────────────

    /**
     * Serializes all Rating objects to text and writes to ratings.txt.
     * Format: ratingId|raterId|rateeId|sessionId|score|feedback
     */
    private void saveRatingsToFile() {
        ArrayList<String> lines = new ArrayList<>();

        for (Rating rating : appData.getRatings()) {
            String line = rating.getRatingId()
                    + Constants.FIELD_DELIMITER + rating.getRaterId()
                    + Constants.FIELD_DELIMITER + rating.getRateeId()
                    + Constants.FIELD_DELIMITER + rating.getSessionId()
                    + Constants.FIELD_DELIMITER + rating.getScore()
                    + Constants.FIELD_DELIMITER + rating.getFeedback();
            lines.add(line);
        }

        FileManager.writeLines(Constants.RATINGS_FILE, lines);
    }
}
