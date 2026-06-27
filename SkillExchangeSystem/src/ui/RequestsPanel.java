package ui;

import model.SkillRequest;
import model.User;
import service.RequestService;
import service.SessionService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Requests screen.
 * Shows two tabs:
 *   1. Incoming — requests sent TO the user; can Accept or Reject each
 *   2. Sent     — requests the user sent to others; shows current status
 *
 * Accepting a request automatically creates a Session (handled in RequestService).
 * Ongoing sessions can be marked as Completed from the Sessions sub-panel.
 */
public class RequestsPanel extends JPanel {

    private MainFrame       mainFrame;
    private RequestService  requestService;
    private SessionService  sessionService;
    private ApplicationData appData;

    // ─── Incoming table ───────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel incomingModel;
    private JTable                              incomingTable;
    private JLabel                              incomingStatus;
    private ArrayList<SkillRequest>             incomingCache = new ArrayList<>();

    // ─── Sent table ───────────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel sentModel;
    private JTable                              sentTable;

    // ─── Sessions table ───────────────────────────────────────────────────────

    private javax.swing.table.DefaultTableModel sessionModel;
    private JTable                              sessionTable;
    private JLabel                              sessionStatus;
    private ArrayList<model.Session>            sessionCache = new ArrayList<>();

    // ─── Constructor ──────────────────────────────────────────────────────────

    public RequestsPanel(MainFrame mainFrame) {
        this.mainFrame      = mainFrame;
        this.requestService = new RequestService();
        this.sessionService = new SessionService();
        this.appData        = ApplicationData.getInstance();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        add(makeHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(12, 20, 16, 20));
        tabs.addTab("Incoming Requests", buildIncomingTab());
        tabs.addTab("Sent Requests",     buildSentTab());
        tabs.addTab("Active Sessions",   buildSessionTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(30, 50, 90));
        h.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel("Skill Exchange Requests");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JButton back = makeButton("Back to Dashboard", new Color(60, 80, 120));
        back.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_DASHBOARD));
        h.add(title, BorderLayout.WEST);
        h.add(back, BorderLayout.EAST);
        return h;
    }

    // ─── Incoming Tab ─────────────────────────────────────────────────────────

    private JPanel buildIncomingTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Request ID", "From (User ID)", "Skill Requested", "Message", "Status"};
        incomingModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        incomingTable = new JTable(incomingModel);
        styleTable(incomingTable);

        JScrollPane scroll = new JScrollPane(incomingTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));

        incomingStatus = new JLabel(" ");
        incomingStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        incomingStatus.setBorder(new EmptyBorder(4, 4, 4, 4));

        JButton acceptBtn = makeButton("Accept Selected", new Color(30, 140, 80));
        acceptBtn.addActionListener(e -> handleAccept());

        JButton rejectBtn = makeButton("Reject Selected", new Color(180, 50, 50));
        rejectBtn.addActionListener(e -> handleReject());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnRow.setBackground(new Color(245, 247, 250));
        btnRow.add(acceptBtn);
        btnRow.add(rejectBtn);
        btnRow.add(incomingStatus);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    // ─── Sent Tab ─────────────────────────────────────────────────────────────

    private JPanel buildSentTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Request ID", "To (User ID)", "Skill Requested", "Message", "Status"};
        sentModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        sentTable = new JTable(sentModel);
        styleTable(sentTable);

        JScrollPane scroll = new JScrollPane(sentTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── Sessions Tab ─────────────────────────────────────────────────────────

    private JPanel buildSessionTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Session ID", "Skill", "Teacher ID", "Learner ID", "Status"};
        sessionModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        sessionTable = new JTable(sessionModel);
        styleTable(sessionTable);

        JScrollPane scroll = new JScrollPane(sessionTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));

        sessionStatus = new JLabel(" ");
        sessionStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton completeBtn = makeButton("Mark Session Completed", new Color(40, 100, 200));
        completeBtn.addActionListener(e -> handleMarkComplete());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnRow.setBackground(new Color(245, 247, 250));
        btnRow.add(completeBtn);
        btnRow.add(sessionStatus);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    public void refresh() {
        // Incoming
        incomingCache = requestService.getIncomingRequests();
        incomingModel.setRowCount(0);
        for (SkillRequest req : incomingCache) {
            User sender = appData.findUserById(req.getSenderId());
            String from = sender != null ? sender.getName() + " (" + req.getSenderId() + ")" : req.getSenderId();
            incomingModel.addRow(new Object[]{
                req.getRequestId(), from, req.getSkillName(),
                req.getMessage(), req.getStatus()
            });
        }
        incomingStatus.setText(" ");

        // Sent
        sentModel.setRowCount(0);
        for (SkillRequest req : requestService.getSentRequests()) {
            User receiver = appData.findUserById(req.getReceiverId());
            String to = receiver != null ? receiver.getName() + " (" + req.getReceiverId() + ")" : req.getReceiverId();
            sentModel.addRow(new Object[]{
                req.getRequestId(), to, req.getSkillName(),
                req.getMessage(), req.getStatus()
            });
        }

        // Sessions
        sessionCache = sessionService.getMySessions();
        sessionModel.setRowCount(0);
        for (model.Session s : sessionCache) {
            User teacher = appData.findUserById(s.getTeacherId());
            User learner = appData.findUserById(s.getLearnerId());
            String teacherName = teacher != null ? teacher.getName() : s.getTeacherId();
            String learnerName = learner != null ? learner.getName() : s.getLearnerId();
            sessionModel.addRow(new Object[]{
                s.getSessionId(), s.getSkillName(),
                teacherName, learnerName, s.getStatus()
            });
        }
        sessionStatus.setText(" ");
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleAccept() {
        int row = incomingTable.getSelectedRow();
        if (row < 0) { incomingStatus.setText("Select a request first."); return; }
        SkillRequest req = incomingCache.get(row);
        String error = requestService.acceptRequest(req.getRequestId());
        if (error != null) {
            incomingStatus.setForeground(new Color(200, 50, 50));
            incomingStatus.setText(error);
        } else {
            incomingStatus.setForeground(new Color(40, 160, 80));
            incomingStatus.setText("Request accepted. A new session has started!");
            refresh();
        }
    }

    private void handleReject() {
        int row = incomingTable.getSelectedRow();
        if (row < 0) { incomingStatus.setText("Select a request first."); return; }
        SkillRequest req = incomingCache.get(row);
        String error = requestService.rejectRequest(req.getRequestId());
        if (error != null) {
            incomingStatus.setForeground(new Color(200, 50, 50));
            incomingStatus.setText(error);
        } else {
            incomingStatus.setForeground(new Color(40, 160, 80));
            incomingStatus.setText("Request rejected.");
            refresh();
        }
    }

    private void handleMarkComplete() {
        int row = sessionTable.getSelectedRow();
        if (row < 0) { sessionStatus.setText("Select a session first."); return; }
        model.Session session = sessionCache.get(row);
        String error = sessionService.markCompleted(session.getSessionId());
        if (error != null) {
            sessionStatus.setForeground(new Color(200, 50, 50));
            sessionStatus.setText(error);
        } else {
            sessionStatus.setForeground(new Color(40, 160, 80));
            sessionStatus.setText("Session marked as completed. You can now rate this user in Ratings.");
            refresh();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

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
