package ui;

import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login screen.
 * Allows an existing user to sign in with their email and password.
 * On success, navigates to the Dashboard.
 * Provides a link to go to the Registration screen.
 */
public class LoginPanel extends JPanel {

    private MainFrame   mainFrame;
    private UserService userService;

    // ─── Form Fields ──────────────────────────────────────────────────────────

    private JTextField     emailField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame   = mainFrame;
        this.userService = new UserService();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        // Card container centered on screen
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220), 1),
                new EmptyBorder(40, 50, 40, 50)
        ));
        card.setMaximumSize(new Dimension(400, 400));

        // Title
        JLabel title = new JLabel("Skill Exchange System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(30, 40, 60));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 0, 10, 0));

        emailField    = new JTextField();
        passwordField = new JPasswordField();

        form.add(makeLabel("Email Address"));
        form.add(styleField(emailField));
        form.add(makeLabel("Password"));
        form.add(styleField(passwordField));

        // Error label (hidden by default)
        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Login button
        JButton loginBtn = makeButton("Sign In", new Color(40, 100, 200));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        // Register link
        JButton registerLink = new JButton("Don't have an account? Register");
        registerLink.setFont(new Font("SansSerif", Font.PLAIN, 12));
        registerLink.setForeground(new Color(40, 100, 200));
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerLink.addActionListener(e -> {
            clearFields();
            mainFrame.showPanel(MainFrame.PANEL_REGISTER);
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(form);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(registerLink);

        add(card);
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        String error = userService.login(email, password);

        if (error != null) {
            showError(error);
        } else {
            clearFields();
            showError(" ");
            mainFrame.showPanel(MainFrame.PANEL_DASHBOARD);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void showError(String message) {
        errorLabel.setText(message);
    }

    private void clearFields() {
        emailField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(60, 70, 90));
        return label;
    }

    private JTextField styleField(JTextField field) {
        field.setPreferredSize(new Dimension(0, 34));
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
        btn.setPreferredSize(new Dimension(200, 38));
        btn.setMaximumSize(new Dimension(300, 38));
        return btn;
    }
}
