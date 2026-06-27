package ui;

import model.User;
import service.RatingService;
import service.RequestService;
import service.SessionService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dashboard — the home screen after login.
 * Shows a welcome message, live stats, and navigation buttons to all features.
 */
public class DashboardPanel extends JPanel {

    private MainFrame      mainFrame;
    private ApplicationData appData;
    private RatingService  ratingService;
    private RequestService requestService;
    private SessionService sessionService;

    // ─── Dynamic Labels ───────────────────────────────────────────────────────

    private JLabel welcomeLabel;
    private JLabel teachCountLabel;
    private JLabel learnCountLabel;
    private JLabel pendingLabel;
    private JLabel ratingLabel;
    private JLabel sessionLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame      = mainFrame;
        this.appData        = ApplicationData.getInstance();
        this.ratingService  = new RatingService();
        this.requestService = new RequestService();
        this.sessionService = new SessionService();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ── Top bar ──
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 50, 90));
        topBar.setBorder(new EmptyBorder(14, 24, 14, 24));

        welcomeLabel = new JLabel("Welcome!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(200, 60, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            new service.UserService().logout();
            mainFrame.showPanel(MainFrame.PANEL_LOGIN);
        });

        topBar.add(welcomeLabel, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // ── Stats row ──
        JPanel statsRow = new JPanel(new GridLayout(1, 5, 12, 0));
        statsRow.setBackground(new Color(245, 247, 250));
        statsRow.setBorder(new EmptyBorder(18, 24, 0, 24));

        teachCountLabel  = makeStatCard("Skills I Teach", "0", new Color(40, 120, 200));
        learnCountLabel  = makeStatCard("Skills to Learn", "0", new Color(80, 160, 80));
        pendingLabel     = makeStatCard("Pending Requests", "0", new Color(200, 140, 30));
        sessionLabel     = makeStatCard("Active Sessions", "0", new Color(140, 60, 200));
        ratingLabel      = makeStatCard("My Avg Rating", "—", new Color(200, 80, 80));

        statsRow.add(teachCountLabel.getParent());
        statsRow.add(learnCountLabel.getParent());
        statsRow.add(pendingLabel.getParent());
        statsRow.add(sessionLabel.getParent());
        statsRow.add(ratingLabel.getParent());

        // ── Nav buttons ──
        JPanel navGrid = new JPanel(new GridLayout(3, 3, 14, 14));
        navGrid.setBackground(new Color(245, 247, 250));
        navGrid.setBorder(new EmptyBorder(18, 24, 24, 24));

        navGrid.add(navBtn("My Profile",        "Edit your name and bio",              MainFrame.PANEL_EDIT_PROFILE, new Color(40, 100, 180)));
        navGrid.add(navBtn("Manage Skills",      "Add or remove your skills",           MainFrame.PANEL_SKILLS,       new Color(30, 140, 80)));
        navGrid.add(navBtn("Search Users",       "Find people by skill",                MainFrame.PANEL_SEARCH,       new Color(140, 80, 180)));
        navGrid.add(navBtn("Requests",           "View and respond to requests",        MainFrame.PANEL_REQUESTS,     new Color(200, 120, 30)));
        navGrid.add(navBtn("Rate a Session",     "Give feedback after a session",       MainFrame.PANEL_RATINGS,      new Color(180, 50, 50)));
        navGrid.add(navBtn("Learning History",   "See your completed exchanges",        MainFrame.PANEL_HISTORY,      new Color(40, 160, 160)));
        navGrid.add(new JPanel());   // empty cells for layout balance
        navGrid.add(new JPanel());
        navGrid.add(new JPanel());

        for (Component c : navGrid.getComponents()) {
            if (c instanceof JPanel) c.setBackground(new Color(245, 247, 250));
        }

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(245, 247, 250));
        center.add(statsRow, BorderLayout.NORTH);
        center.add(navGrid, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    /**
     * Called every time the Dashboard is shown.
     * Updates all stat labels with the latest data.
     */
    public void refresh() {
        User user = appData.getCurrentUser();
        if (user == null) return;

        welcomeLabel.setText("Welcome, " + user.getName() + "!");

        // Update the number labels inside each stat card
        updateStatValue(teachCountLabel, String.valueOf(user.getSkillsToTeach().size()));
        updateStatValue(learnCountLabel, String.valueOf(user.getSkillsToLearn().size()));
        updateStatValue(pendingLabel,    String.valueOf(requestService.getPendingIncomingRequests().size()));
        updateStatValue(sessionLabel,    String.valueOf(sessionService.getOngoingSessions().size()));

        double avg = ratingService.getAverageRating();
        updateStatValue(ratingLabel, avg == 0.0 ? "—" : String.valueOf(avg) + " / 5");
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Creates a stat card — a small panel with a colour bar, a value, and a label.
     * Returns the JLabel for the value so it can be updated in refresh().
     */
    private JLabel makeStatCard(String title, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 225, 230)),
                        new EmptyBorder(12, 14, 12, 14)
                )
        ));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(titleLabel);

        return valueLabel;
    }

    /** Updates just the value text of a stat card's value label. */
    private void updateStatValue(JLabel valueLabel, String newValue) {
        valueLabel.setText(newValue);
    }

    /**
     * Creates a navigation button card for the main nav grid.
     */
    private JPanel navBtn(String title, String subtitle, String panelKey, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 225, 230)),
                        new EmptyBorder(14, 16, 14, 16)
                )
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(30, 40, 60));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLabel.setForeground(Color.GRAY);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBackground(Color.WHITE);
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(subLabel);

        card.add(text, BorderLayout.CENTER);

        // Make the entire card clickable
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                mainFrame.showPanel(panelKey);
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(245, 248, 255));
                text.setBackground(new Color(245, 248, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE);
                text.setBackground(Color.WHITE);
            }
        });

        return card;
    }
}
