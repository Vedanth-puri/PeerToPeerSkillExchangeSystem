package service;

import model.SkillRequest;
import model.User;
import storage.FileManager;
import util.ApplicationData;
import util.Constants;
import util.Validator;

import java.util.ArrayList;

/**
 * Handles all business logic for SkillRequests.
 * Covers sending, accepting, rejecting, and listing requests.
 *
 * When a request is accepted, a new Session is automatically created
 * via SessionService.
 */
public class RequestService {

    private ApplicationData appData;
    private SessionService  sessionService;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public RequestService() {
        this.appData        = ApplicationData.getInstance();
        this.sessionService = new SessionService();
    }

    // ─── Send Request ─────────────────────────────────────────────────────────

    /**
     * Sends a skill exchange request from the logged-in user to another user.
     *
     * Rules:
     *   - Cannot send a request to yourself
     *   - Cannot send a duplicate request (same sender + receiver + skill + PENDING)
     *   - The receiver must have that skill in their teach list
     *
     * @param receiverId The userId of the user being requested
     * @param skillName  The specific skill being requested
     * @param message    An optional introductory message from the sender
     * @return null if successful, error message otherwise
     */
    public String sendRequest(String receiverId, String skillName, String message) {

        User sender = appData.getCurrentUser();
        if (sender == null) return "No user is logged in.";

        String skillError = Validator.requireNonEmpty(skillName, "Skill name");
        if (skillError != null) return skillError;

        // Cannot send to yourself
        if (sender.getUserId().equals(receiverId)) {
            return "You cannot send a skill request to yourself.";
        }

        // Check that receiver exists
        User receiver = appData.findUserById(receiverId);
        if (receiver == null) return "Receiver user not found.";

        // Check that receiver actually teaches this skill
        boolean canTeach = false;
        for (String s : receiver.getSkillsToTeach()) {
            if (s.equalsIgnoreCase(skillName.trim())) {
                canTeach = true;
                break;
            }
        }
        if (!canTeach) {
            return receiver.getName() + " does not teach '" + skillName + "'.";
        }

        // Check for duplicate pending request
        for (SkillRequest req : appData.getRequests()) {
            if (req.getSenderId().equals(sender.getUserId())
                    && req.getReceiverId().equals(receiverId)
                    && req.getSkillName().equalsIgnoreCase(skillName.trim())
                    && req.isPending()) {
                return "You have already sent a pending request for this skill to this user.";
            }
        }

        // Create and save the request
        String reqId = appData.generateRequestId();
        String msg   = (message == null) ? "" : message.trim();
        SkillRequest newRequest = new SkillRequest(reqId, sender.getUserId(), receiverId, skillName.trim(), msg);
        appData.getRequests().add(newRequest);

        saveRequestsToFile();
        return null;
    }

    // ─── Accept Request ───────────────────────────────────────────────────────

    /**
     * Accepts an incoming skill request.
     * Only the receiver (the teacher) can accept a request.
     * Accepting automatically creates a new Session.
     *
     * @param requestId The ID of the request to accept
     * @return null if successful, error message otherwise
     */
    public String acceptRequest(String requestId) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        SkillRequest request = findRequestById(requestId);
        if (request == null) return "Request not found.";

        if (!request.getReceiverId().equals(currentUser.getUserId())) {
            return "You can only accept requests sent to you.";
        }

        if (!request.isPending()) {
            return "This request has already been " + request.getStatus().toLowerCase() + ".";
        }

        // Accept the request
        request.accept();
        saveRequestsToFile();

        // Automatically open a new Session for this exchange
        // Teacher = receiver of request, Learner = sender of request
        String sessionError = sessionService.createSession(
                requestId,
                request.getReceiverId(),    // teacher
                request.getSenderId(),      // learner
                request.getSkillName()
        );

        if (sessionError != null) {
            return "Request accepted but session creation failed: " + sessionError;
        }

        return null;
    }

    // ─── Reject Request ───────────────────────────────────────────────────────

    /**
     * Rejects an incoming skill request.
     * Only the receiver can reject a request.
     *
     * @param requestId The ID of the request to reject
     * @return null if successful, error message otherwise
     */
    public String rejectRequest(String requestId) {

        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return "No user is logged in.";

        SkillRequest request = findRequestById(requestId);
        if (request == null) return "Request not found.";

        if (!request.getReceiverId().equals(currentUser.getUserId())) {
            return "You can only reject requests sent to you.";
        }

        if (!request.isPending()) {
            return "This request has already been " + request.getStatus().toLowerCase() + ".";
        }

        request.reject();
        saveRequestsToFile();
        return null;
    }

    // ─── Query Methods ────────────────────────────────────────────────────────

    /**
     * Returns all requests that were sent TO the currently logged-in user.
     * These are the "inbox" — requests the user must accept or reject.
     *
     * @return ArrayList of incoming SkillRequests
     */
    public ArrayList<SkillRequest> getIncomingRequests() {
        ArrayList<SkillRequest> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (SkillRequest req : appData.getRequests()) {
            if (req.getReceiverId().equals(currentUser.getUserId())) {
                result.add(req);
            }
        }

        return result;
    }

    /**
     * Returns only the PENDING requests incoming to the current user.
     * Used to highlight requests that still need a response.
     *
     * @return ArrayList of pending incoming SkillRequests
     */
    public ArrayList<SkillRequest> getPendingIncomingRequests() {
        ArrayList<SkillRequest> result = new ArrayList<>();
        for (SkillRequest req : getIncomingRequests()) {
            if (req.isPending()) result.add(req);
        }
        return result;
    }

    /**
     * Returns all requests SENT BY the currently logged-in user.
     * Used to let the user track the status of requests they made.
     *
     * @return ArrayList of outgoing SkillRequests
     */
    public ArrayList<SkillRequest> getSentRequests() {
        ArrayList<SkillRequest> result = new ArrayList<>();
        User currentUser = appData.getCurrentUser();
        if (currentUser == null) return result;

        for (SkillRequest req : appData.getRequests()) {
            if (req.getSenderId().equals(currentUser.getUserId())) {
                result.add(req);
            }
        }

        return result;
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Finds a SkillRequest by its unique ID.
     *
     * @param requestId The ID to search for
     * @return The matching SkillRequest, or null if not found
     */
    public SkillRequest findRequestById(String requestId) {
        for (SkillRequest req : appData.getRequests()) {
            if (req.getRequestId().equals(requestId)) {
                return req;
            }
        }
        return null;
    }

    // ─── File Persistence ─────────────────────────────────────────────────────

    /**
     * Serializes all SkillRequest objects to text and writes to requests.txt.
     * Format: requestId|senderId|receiverId|skillName|status|message
     */
    private void saveRequestsToFile() {
        ArrayList<String> lines = new ArrayList<>();

        for (SkillRequest req : appData.getRequests()) {
            String line = req.getRequestId()
                    + Constants.FIELD_DELIMITER + req.getSenderId()
                    + Constants.FIELD_DELIMITER + req.getReceiverId()
                    + Constants.FIELD_DELIMITER + req.getSkillName()
                    + Constants.FIELD_DELIMITER + req.getStatus()
                    + Constants.FIELD_DELIMITER + req.getMessage();
            lines.add(line);
        }

        FileManager.writeLines(Constants.REQUESTS_FILE, lines);
    }
}
