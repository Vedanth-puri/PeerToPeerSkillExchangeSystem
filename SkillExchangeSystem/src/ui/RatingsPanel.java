package ui;

import model.Session;
import model.User;
import service.RatingService;
import service.SessionService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Ratings screen.
 * Shows a list of completed sessions the current user was part of.
 * The user selects a session, picks a score (1-5), writes optional feedback,
 * and submits a rating for the other participant.
 */
public class RatingsPanel extends JPanel {

    private MainFrame       mainFrame;
    private RatingService   ratingService;
    private SessionService  sessionService;
    private ApplicationData appData;

    // ─── Session selector ─────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel sessionModel;
    private JTable                              sessionTable;
    private ArrayList<Session>                  completedSessions = new ArrayList<>();

    // ─── Rating form ──────────────────────────────────────────────────────────

    private JLabel     selectedSessionLabel;
    private JSpinner   scoreSpinner;
    private JTextArea  feedbackArea;
    private JLabel     ratingError;
    private JLabel     ratingSuccess;
    private String     selectedSessionId = null;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public RatingsPanel(MainFrame mainFrame) {
        this.mainFrame      = mainFrame;
        this.ratingService  = new RatingService();
        this.sessionService = new SessionService();
        this.appData        = ApplicationData.getInstance();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        add(makeHeader(), BorderLayout.NORTH);

        // ── Session table ──
        String[] cols = {"Session ID", "Skill", "Your Role", "Other Participant", "Already Rated?"};
        sessionModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        sessionTable = new JTable(sessionModel);
        sessionTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sessionTable.setRowHeight(28);
        sessionTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        sessionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sessionTable.setGridColor(new Color(230, 235, 240));
        sessionTable.getSelectionModel().addListSelectionListener(e -> {
            int row = sessionTable.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                Session s = completedSessions.get(row);
                selectedSessionId = s.getSessionId();
                User other = getOtherParticipant(s);
                String otherName = other != null ? other.getName() : "Unknown";
                selectedSessionLabel.setText("Rating session: " + s.getSkillName()
                        + "  |  Other participant: " + otherName);
                ratingError.setText(" ");
                ratingSuccess.setText(" ");
            }
        });

        JScrollPane tableScroll = new JScrollPane(sessionTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
        tableScroll.setPreferredSize(new Dimension(0, 220));

        // ── Rating form ──
        JPanel ratingCard = new JPanel();
        ratingCard.setLayout(new BoxLayout(ratingCard, BoxLayout.Y_AXIS));
        ratingCard.setBackground(Color.WHITE);
        ratingCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(180, 50, 50)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 215, 220)),
                        new EmptyBorder(16, 20, 16, 20)
                )
        ));

        selectedSessionLabel = new JLabel("Select a completed session from the table above.");
        selectedSessionLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        selectedSessionLabel.setForeground(new Color(140, 40, 40));

        // Score spinner (1-5)
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(5, 1, 5, 1);
        scoreSpinner = new JSpinner(spinnerModel);
        scoreSpinner.setFont(new Font("SansSerif", Font.BOLD, 15));
        scoreSpinner.setMaximumSize(new Dimension(80, 36));
        scoreSpinner.setPreferredSize(new Dimension(80, 36));

        feedbackArea = new JTextArea(3, 30);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        feedbackArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(6, 8, 6, 8)
        ));

        JPanel formGrid = new JPanel(new GridLayout(0, 1, 0, 8));
        formGrid.setBackground(Color.WHITE);
        formGrid.setBorder(new EmptyBorder(12, 0, 8, 0));

        JPanel scoreRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        scoreRow.setBackground(Color.WHITE);
        scoreRow.add(scoreSpinner);
        scoreRow.add(Box.createHorizontalStrut(10));
        scoreRow.add(new JLabel("  (1 = Poor, 5 = Excellent)"));

        formGrid.add(makeLabel("Score (1–5)"));
        formGrid.add(scoreRow);
        formGrid.add(makeLabel("Written Feedback (optional)"));
        formGrid.add(new JScrollPane(feedbackArea));

        ratingError   = makeStatusLabel(new Color(200, 50, 50));
        ratingSuccess = makeStatusLabel(new Color(40, 160, 80));

        JButton submitBtn = makeButton("Submit Rating", new Color(180, 50, 50));
        submitBtn.addActionListener(e -> handleSubmitRating());

        ratingCard.add(selectedSessionLabel);
        ratingCard.add(formGrid);
        ratingCard.add(ratingError);
        ratingCard.add(ratingSuccess);
        ratingCard.add(Box.createVerticalStrut(8));
        ratingCard.add(submitBtn);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(new Color(245, 247, 250));
        center.setBorder(new EmptyBorder(14, 24, 20, 24));
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(ratingCard, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(30, 50, 90));
        h.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel("Rate a Session");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JButton back = makeButton("Back to Dashboard", new Color(60, 80, 120));
        back.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_DASHBOARD));
        h.add(title, BorderLayout.WEST);
        h.add(back, BorderLayout.EAST);
        return h;
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    public void refresh() {
        completedSessions = sessionService.getCompletedSessions();
        sessionModel.setRowCount(0);
        User current = appData.getCurrentUser();

        for (Session s : completedSessions) {
            String role;
            User other;
            if (s.getTeacherId().equals(current.getUserId())) {
                role  = "Teacher";
                other = appData.findUserById(s.getLearnerId());
            } else {
                role  = "Learner";
                other = appData.findUserById(s.getTeacherId());
            }
            String otherName = other != null ? other.getName() : "Unknown";
            String alreadyRated = ratingService.hasAlreadyRated(s.getSessionId()) ? "Yes" : "No";
            sessionModel.addRow(new Object[]{
                s.getSessionId(), s.getSkillName(), role, otherName, alreadyRated
            });
        }

        selectedSessionId = null;
        selectedSessionLabel.setText("Select a completed session from the table above.");
        feedbackArea.setText("");
        scoreSpinner.setValue(5);
        ratingError.setText(" ");
        ratingSuccess.setText(" ");
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleSubmitRating() {
        if (selectedSessionId == null) {
            ratingError.setText("Please select a session from the table first.");
            return;
        }
        int score      = (Integer) scoreSpinner.getValue();
        String feedback = feedbackArea.getText().trim();
        String error   = ratingService.submitRating(selectedSessionId, score, feedback);
        if (error != null) {
            ratingError.setText(error);
            ratingSuccess.setText(" ");
        } else {
            ratingError.setText(" ");
            ratingSuccess.setText("Rating submitted successfully!");
            refresh();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private User getOtherParticipant(Session s) {
        User current = appData.getCurrentUser();
        if (current == null) return null;
        if (s.getTeacherId().equals(current.getUserId())) {
            return appData.findUserById(s.getLearnerId());
        } else {
            return appData.findUserById(s.getTeacherId());
        }
    }

    private JLabel makeLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(60, 70, 90));
        return l;
    }

    private JLabel makeStatusLabel(Color c) {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(c);
        return l;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
