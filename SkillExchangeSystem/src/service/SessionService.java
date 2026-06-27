package service;

import model.Session;
import model.User;
import storage.FileManager;
import util.ApplicationData;
import util.Constants;

import java.util.ArrayList;

/**
 * Handles all business logic for Sessions.
 * A Session is created automatically when a SkillRequest is accepted.
 * Either participant can mark the session as completed.
 */
public class SessionService {

    private ApplicationData appData;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public SessionService() {
        this.appData = ApplicationData.getInstance();
    }

    // ─── Create Session ───────────────────────────────────────────────────────

    /**
     * Creates a new ONGOING Session linked to an accepted SkillRequest.
     * Called automatically by RequestService when a request is accepted.
     *
     * @param requestId The ID of the request that was accepted
     * @param teacherId UserId of the person teaching
     * @param learnerId UserId of the person learning
     * @param skillName The skill being exchanged
     * @return null if successful, error message otherwise
     */
    public String createSession(String requestId, String teacherId,
                                String learnerId, String skillName) {

        // Check if a session already exists for this request
        for (Session s : appData.getSessions()) {
            if (s.getRequestId().equals(requestId)) {
                return "A session for this request already exists.";
            }
        }

        String sessionId = appData.generateSessionId();
        Session session  = new Session(sessionId, requestId, teacherId, learnerId, skillName);
        appData.getSessions().add(session);

        saveSessionsToFile();
        return null;
    }

    // ─── Mark Completed ───────────────────────────────────────────────────────

    /**
     * Marks a session as COMPLETED.
     * Only the teacher or learner of that session can mark it as done.
     *
     * @param sessionId The ID of the session to complete
     * @return null if successful, error message otherwise
     */
    public String markCompleted(String sessionId) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        Session session = findSessionById(sessionId);
        if (session == null) return "Session not found.";

        // Only participants can mark the session
        boolean isParticipant = session.getTeacherId().equals(currentUser.getUserId())
                             || session.getLearnerId().equals(currentUser.getUserId());

        if (!isParticipant) {
            return "You are not a participant in this session.";
        }

        if (session.isCompleted()) {
            return "This session has already been marked as completed.";
        }

        session.markCompleted();
        saveSessionsToFile();
        return null;
    }

    // ─── Query Methods ────────────────────────────────────────────────────────

    /**
     * Returns all sessions where the current user is either the teacher or learner.
     *
     * @return ArrayList of all Sessions involving the current user
     */
    public ArrayList<Session> getMySessions() {
        ArrayList<Session> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (Session session : appData.getSessions()) {
            if (session.getTeacherId().equals(currentUser.getUserId())
                    || session.getLearnerId().equals(currentUser.getUserId())) {
                result.add(session);
            }
        }

        return result;
    }

    /**
     * Returns only the COMPLETED sessions involving the current user.
     * Used in the Learning History screen.
     *
     * @return ArrayList of completed Sessions for the current user
     */
    public ArrayList<Session> getCompletedSessions() {
        ArrayList<Session> result = new ArrayList<>();
        for (Session session : getMySessions()) {
            if (session.isCompleted()) result.add(session);
        }
        return result;
    }

    /**
     * Returns only the ONGOING sessions involving the current user.
     * Used to show active exchanges that can still be marked as done.
     *
     * @return ArrayList of ongoing Sessions for the current user
     */
    public ArrayList<Session> getOngoingSessions() {
        ArrayList<Session> result = new ArrayList<>();
        for (Session session : getMySessions()) {
            if (!session.isCompleted()) result.add(session);
        }
        return result;
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Finds a Session by its unique ID.
     *
     * @param sessionId The ID to search for
     * @return The matching Session, or null if not found
     */
    public Session findSessionById(String sessionId) {
        for (Session session : appData.getSessions()) {
            if (session.getSessionId().equals(sessionId)) {
                return session;
            }
        }
        return null;
    }

    // ─── File Persistence ─────────────────────────────────────────────────────

    /**
     * Serializes all Session objects to text and writes to sessions.txt.
     * Format: sessionId|requestId|teacherId|learnerId|skillName|status
     */
    public void saveSessionsToFile() {
        ArrayList<String> lines = new ArrayList<>();

        for (Session session : appData.getSessions()) {
            String line = session.getSessionId()
                    + Constants.FIELD_DELIMITER + session.getRequestId()
                    + Constants.FIELD_DELIMITER + session.getTeacherId()
                    + Constants.FIELD_DELIMITER + session.getLearnerId()
                    + Constants.FIELD_DELIMITER + session.getSkillName()
                    + Constants.FIELD_DELIMITER + session.getStatus();
            lines.add(line);
        }

        FileManager.writeLines(Constants.SESSIONS_FILE, lines);
    }
}
