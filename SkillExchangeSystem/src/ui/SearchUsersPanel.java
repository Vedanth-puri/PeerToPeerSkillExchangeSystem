package ui;

import model.User;
import service.RatingService;
import service.RequestService;
import service.UserService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Search Users screen.
 * Lets the logged-in user search for other users by skill name.
 * Displays matching users in a table and allows sending a skill request.
 */
public class SearchUsersPanel extends JPanel {

    private MainFrame       mainFrame;
    private UserService     userService;
    private RequestService  requestService;
    private RatingService   ratingService;
    private ApplicationData appData;

    // ─── Search ───────────────────────────────────────────────────────────────

    private JTextField searchField;
    private JLabel     searchError;

    // ─── Results Table ────────────────────────────────────────────────────────

    private String[]            columnNames = {"Name", "Email", "Skills They Teach", "Avg Rating"};
    private Object[][]          tableData   = {};
    private JTable              resultTable;
    private javax.swing.table.DefaultTableModel tableModel;

    // ─── Request Panel ────────────────────────────────────────────────────────

    private JLabel      selectedUserLabel;
    private JTextField  requestSkillField;
    private JTextField  requestMessageField;
    private JLabel      requestError;
    private JLabel      requestSuccess;
    private String      selectedUserId = null;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public SearchUsersPanel(MainFrame mainFrame) {
        this.mainFrame      = mainFrame;
        this.userService    = new UserService();
        this.requestService = new RequestService();
        this.ratingService  = new RatingService();
        this.appData        = ApplicationData.getInstance();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        add(makeHeader(), BorderLayout.NORTH);

        // ── Search bar ──
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(new Color(245, 247, 250));
        searchBar.setBorder(new EmptyBorder(8, 24, 0, 24));

        searchField = new JTextField(24);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 210)),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JButton searchBtn = makeButton("Search", new Color(40, 100, 200));
        searchBtn.addActionListener(e -> handleSearch());

        JButton showAllBtn = makeButton("Show All Users", new Color(80, 80, 100));
        showAllBtn.addActionListener(e -> showAllUsers());

        searchError = new JLabel(" ");
        searchError.setForeground(new Color(200, 50, 50));
        searchError.setFont(new Font("SansSerif", Font.PLAIN, 12));

        searchBar.add(new JLabel("Search by Skill:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        searchBar.add(searchError);

        // ── Results table ──
        tableModel  = new javax.swing.table.DefaultTableModel(tableData, columnNames) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        resultTable.setRowHeight(28);
        resultTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.setGridColor(new Color(230, 235, 240));

        resultTable.getSelectionModel().addListSelectionListener(e -> {
            int row = resultTable.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                selectedUserId = (String) resultTable.getClientProperty("userId_" + row);
                selectedUserLabel.setText("Sending request to: " + tableModel.getValueAt(row, 0));
                requestError.setText(" ");
                requestSuccess.setText(" ");
            }
        });

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));

        // ── Request form ──
        JPanel requestCard = new JPanel();
        requestCard.setLayout(new BoxLayout(requestCard, BoxLayout.Y_AXIS));
        requestCard.setBackground(Color.WHITE);
        requestCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(140, 60, 200)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 215, 220)),
                        new EmptyBorder(14, 18, 14, 18)
                )
        ));

        selectedUserLabel = new JLabel("Select a user from the table above to send a request.");
        selectedUserLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        selectedUserLabel.setForeground(new Color(100, 60, 180));

        requestSkillField   = new JTextField();
        requestMessageField = new JTextField();
        requestError        = new JLabel(" ");
        requestSuccess      = new JLabel(" ");
        requestError.setForeground(new Color(200, 50, 50));
        requestError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        requestSuccess.setForeground(new Color(40, 160, 80));
        requestSuccess.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel reqForm = new JPanel(new GridLayout(0, 1, 0, 6));
        reqForm.setBackground(Color.WHITE);
        reqForm.setBorder(new EmptyBorder(10, 0, 8, 0));
        reqForm.add(makeLabel("Skill to Request"));
        reqForm.add(styleField(requestSkillField));
        reqForm.add(makeLabel("Message (optional)"));
        reqForm.add(styleField(requestMessageField));

        JButton sendBtn = makeButton("Send Request", new Color(140, 60, 200));
        sendBtn.addActionListener(e -> handleSendRequest());

        requestCard.add(selectedUserLabel);
        requestCard.add(reqForm);
        requestCard.add(requestError);
        requestCard.add(requestSuccess);
        requestCard.add(Box.createVerticalStrut(6));
        requestCard.add(sendBtn);

        // ── Layout ──
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(new Color(245, 247, 250));
        center.setBorder(new EmptyBorder(0, 24, 10, 24));
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(requestCard, BorderLayout.SOUTH);

        add(searchBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(30, 50, 90));
        h.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel("Search Users by Skill");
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
        searchField.setText("");
        searchError.setText(" ");
        requestSkillField.setText("");
        requestMessageField.setText("");
        requestError.setText(" ");
        requestSuccess.setText(" ");
        selectedUserId = null;
        selectedUserLabel.setText("Select a user from the table above to send a request.");
        populateTable(userService.getAllOtherUsers());
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            searchError.setText("Please enter a skill name to search.");
            return;
        }
        searchError.setText(" ");
        populateTable(userService.searchBySkill(query));
    }

    private void showAllUsers() {
        searchField.setText("");
        searchError.setText(" ");
        populateTable(userService.getAllOtherUsers());
    }

    private void handleSendRequest() {
        if (selectedUserId == null) {
            requestError.setText("Please select a user from the table first.");
            return;
        }
        String skill   = requestSkillField.getText().trim();
        String message = requestMessageField.getText().trim();
        String error   = requestService.sendRequest(selectedUserId, skill, message);
        if (error != null) {
            requestError.setText(error);
            requestSuccess.setText(" ");
        } else {
            requestError.setText(" ");
            requestSuccess.setText("Request sent successfully!");
            requestSkillField.setText("");
            requestMessageField.setText("");
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void populateTable(ArrayList<User> users) {
        tableModel.setRowCount(0);
        resultTable.putClientProperty("rowCount", users.size());
        for (int i = 0; i < users.size(); i++) {
            User u     = users.get(i);
            double avg = ratingService.getAverageRatingForUser(u.getUserId());
            String rating = avg == 0.0 ? "No ratings" : avg + " / 5";
            String skills = String.join(", ", u.getSkillsToTeach());
            tableModel.addRow(new Object[]{u.getName(), u.getEmail(), skills, rating});
            resultTable.putClientProperty("userId_" + i, u.getUserId());
        }
        if (users.isEmpty()) {
            requestError.setText("No users found for that skill.");
        }
    }

    private JLabel makeLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(60, 70, 90));
        return l;
    }

    private JTextField styleField(JTextField f) {
        f.setPreferredSize(new Dimension(0, 32));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return f;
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
