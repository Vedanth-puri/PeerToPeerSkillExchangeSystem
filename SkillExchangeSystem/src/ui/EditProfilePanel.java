package ui;

import model.User;
import service.UserService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Edit Profile screen.
 * Lets the logged-in user update their display name and bio,
 * or change their password.
 */
public class EditProfilePanel extends JPanel {

    private MainFrame       mainFrame;
    private UserService     userService;
    private ApplicationData appData;

    // ─── Profile Fields ───────────────────────────────────────────────────────

    private JTextField nameField;
    private JTextArea  bioArea;
    private JLabel     profileError;
    private JLabel     profileSuccess;

    // ─── Password Fields ──────────────────────────────────────────────────────

    private JPasswordField currentPwField;
    private JPasswordField newPwField;
    private JPasswordField confirmPwField;
    private JLabel         pwError;
    private JLabel         pwSuccess;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public EditProfilePanel(MainFrame mainFrame) {
        this.mainFrame   = mainFrame;
        this.userService = new UserService();
        this.appData     = ApplicationData.getInstance();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        add(makeHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setBackground(new Color(245, 247, 250));
        body.setBorder(new EmptyBorder(20, 24, 24, 24));
        body.add(buildProfileCard());
        body.add(buildPasswordCard());

        add(body, BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 50, 90));
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("Edit Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);

        JButton back = new JButton("Back to Dashboard");
        back.setBackground(new Color(60, 80, 120));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);
        back.setBorderPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_DASHBOARD));

        header.add(title, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JPanel buildProfileCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel heading = new JLabel("Profile Information");
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        bioArea   = new JTextArea(4, 20);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bioArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(4, 8, 4, 8)
        ));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 0, 8, 0));
        form.add(makeLabel("Full Name"));
        form.add(styleField(nameField));
        form.add(makeLabel("Bio"));
        form.add(new JScrollPane(bioArea));

        profileError   = makeStatusLabel(new Color(200, 50, 50));
        profileSuccess = makeStatusLabel(new Color(40, 160, 80));

        JButton saveBtn = makeButton("Save Changes", new Color(40, 100, 200));
        saveBtn.addActionListener(e -> handleSaveProfile());

        card.add(heading);
        card.add(form);
        card.add(profileError);
        card.add(profileSuccess);
        card.add(Box.createVerticalStrut(8));
        card.add(saveBtn);
        return card;
    }

    private JPanel buildPasswordCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel heading = new JLabel("Change Password");
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentPwField = new JPasswordField();
        newPwField     = new JPasswordField();
        confirmPwField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 0, 8, 0));
        form.add(makeLabel("Current Password"));
        form.add(styleField(currentPwField));
        form.add(makeLabel("New Password"));
        form.add(styleField(newPwField));
        form.add(makeLabel("Confirm New Password"));
        form.add(styleField(confirmPwField));

        pwError   = makeStatusLabel(new Color(200, 50, 50));
        pwSuccess = makeStatusLabel(new Color(40, 160, 80));

        JButton changeBtn = makeButton("Change Password", new Color(160, 60, 30));
        changeBtn.addActionListener(e -> handleChangePassword());

        card.add(heading);
        card.add(form);
        card.add(pwError);
        card.add(pwSuccess);
        card.add(Box.createVerticalStrut(8));
        card.add(changeBtn);
        return card;
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    public void refresh() {
        User user = appData.getCurrentUser();
        if (user == null) return;
        nameField.setText(user.getName());
        bioArea.setText(user.getBio());
        profileError.setText(" ");
        profileSuccess.setText(" ");
        pwError.setText(" ");
        pwSuccess.setText(" ");
        currentPwField.setText("");
        newPwField.setText("");
        confirmPwField.setText("");
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleSaveProfile() {
        String name = nameField.getText().trim();
        String bio  = bioArea.getText().trim();
        String error = userService.editProfile(name, bio);
        if (error != null) {
            profileError.setText(error);
            profileSuccess.setText(" ");
        } else {
            profileError.setText(" ");
            profileSuccess.setText("Profile updated successfully.");
        }
    }

    private void handleChangePassword() {
        String current = new String(currentPwField.getPassword());
        String newPw   = new String(newPwField.getPassword());
        String confirm = new String(confirmPwField.getPassword());
        String error   = userService.changePassword(current, newPw, confirm);
        if (error != null) {
            pwError.setText(error);
            pwSuccess.setText(" ");
        } else {
            pwError.setText(" ");
            pwSuccess.setText("Password changed successfully.");
            currentPwField.setText("");
            newPwField.setText("");
            confirmPwField.setText("");
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(60, 70, 90));
        return l;
    }

    private JLabel makeStatusLabel(Color color) {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(color);
        return l;
    }

    private JTextField styleField(JTextField field) {
        field.setPreferredSize(new Dimension(0, 34));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }
}
