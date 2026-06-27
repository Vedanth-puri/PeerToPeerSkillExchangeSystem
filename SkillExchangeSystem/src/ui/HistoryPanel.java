package ui;

import model.Rating;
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
 * Learning History screen.
 * Shows two tabs:
 *   1. Completed Sessions — every exchange the user has finished
 *   2. Ratings Received   — all feedback and scores given to the user by others
 *
 * Also shows the user's overall average rating at the top.
 */
public class HistoryPanel extends JPanel {

    private MainFrame       mainFrame;
    private RatingService   ratingService;
    private SessionService  sessionService;
    private ApplicationData appData;

    // ─── Summary banner ───────────────────────────────────────────────────────

    private JLabel avgRatingLabel;
    private JLabel totalSessionsLabel;

    // ─── Sessions tab ─────────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel sessionModel;

    // ─── Ratings tab ──────────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel ratingsModel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public HistoryPanel(MainFrame mainFrame) {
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
        add(makeSummaryBar(), BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(30, 50, 90));
        h.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel("Learning History");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JButton back = makeButton("Back to Dashboard", new Color(60, 80, 120));
        back.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_DASHBOARD));
        h.add(title, BorderLayout.WEST);
        h.add(back, BorderLayout.EAST);
        return h;
    }

    private JPanel makeSummaryBar() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(245, 247, 250));

        // Summary cards at the top
        JPanel summaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        summaryRow.setBackground(new Color(245, 247, 250));
        summaryRow.setBorder(new EmptyBorder(4, 20, 0, 20));

        avgRatingLabel    = makeSummaryCard("Average Rating Received", "—");
        totalSessionsLabel = makeSummaryCard("Sessions Completed", "0");

        summaryRow.add(avgRatingLabel.getParent());
        summaryRow.add(totalSessionsLabel.getParent());

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(8, 20, 16, 20));
        tabs.addTab("Completed Sessions", buildSessionsTab());
        tabs.addTab("Ratings Received",   buildRatingsTab());

        wrapper.add(summaryRow, BorderLayout.NORTH);
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }

    // ─── Sessions Tab ─────────────────────────────────────────────────────────

    private JPanel buildSessionsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Session ID", "Skill Exchanged", "My Role", "Other Participant", "Status"};
        sessionModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(sessionModel);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── Ratings Tab ──────────────────────────────────────────────────────────

    private JPanel buildRatingsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Rating ID", "Rated By", "Session ID", "Score", "Stars", "Feedback"};
        ratingsModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(ratingsModel);
        styleTable(table);

        // Wider feedback column
        table.getColumnModel().getColumn(5).setPreferredWidth(220);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    public void refresh() {
        User current = appData.getCurrentUser();
        if (current == null) return;

        // Summary stats
        ArrayList<Session> completed = sessionService.getCompletedSessions();
        double avg = ratingService.getAverageRating();

        updateSummaryCard(totalSessionsLabel, String.valueOf(completed.size()));
        updateSummaryCard(avgRatingLabel, avg == 0.0 ? "No ratings yet" : avg + " / 5");

        // Sessions table
        sessionModel.setRowCount(0);
        for (Session s : completed) {
            String role;
            User other;
            if (s.getTeacherId().equals(current.getUserId())) {
                role  = "Teacher";
                other = appData.findUserById(s.getLearnerId());
            } else {
                role  = "Learner";
                other = appData.findUserById(s.getTeacherId());
            }
            String otherName = other != null ? other.getName() : s.getTeacherId();
            sessionModel.addRow(new Object[]{
                s.getSessionId(), s.getSkillName(), role, otherName, s.getStatus()
            });
        }

        // Ratings table
        ratingsModel.setRowCount(0);
        for (Rating r : ratingService.getRatingsReceived()) {
            User rater = appData.findUserById(r.getRaterId());
            String raterName = rater != null ? rater.getName() : r.getRaterId();
            ratingsModel.addRow(new Object[]{
                r.getRatingId(), raterName, r.getSessionId(),
                r.getScore() + " / 5", r.getStarDisplay(), r.getFeedback()
            });
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Creates a small summary stat card.
     * Returns the value JLabel so it can be updated in refresh().
     */
    private JLabel makeSummaryCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(40, 160, 160)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 215, 220)),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));
        card.setPreferredSize(new Dimension(220, 75));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(new Color(40, 160, 160));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        titleLabel.setForeground(Color.GRAY);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(titleLabel);
        return valueLabel;
    }

    private void updateSummaryCard(JLabel label, String value) {
        label.setText(value);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(230, 235, 240));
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
