package ui;

import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Registration screen.
 * Collects name, email, password, confirm password, and an optional bio.
 * Calls UserService.register() and navigates to Login on success.
 */
public class RegisterPanel extends JPanel {

    private MainFrame   mainFrame;
    private UserService userService;

    // ─── Form Fields ──────────────────────────────────────────────────────────

    private JTextField     nameField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextArea      bioArea;
    private JLabel         errorLabel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public RegisterPanel(MainFrame mainFrame) {
        this.mainFrame   = mainFrame;
        this.userService = new UserService();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220), 1),
                new EmptyBorder(35, 50, 35, 50)
        ));

        JLabel title = new JLabel("Create an Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(30, 40, 60));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form grid
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 0, 8, 0));

        nameField     = new JTextField();
        emailField    = new JTextField();
        passwordField = new JPasswordField();
        confirmField  = new JPasswordField();
        bioArea       = new JTextArea(3, 20);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bioArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                new EmptyBorder(4, 8, 4, 8)
        ));

        form.add(makeLabel("Full Name *"));
        form.add(styleField(nameField));
        form.add(makeLabel("Email Address *"));
        form.add(styleField(emailField));
        form.add(makeLabel("Password * (min 6 characters)"));
        form.add(styleField(passwordField));
        form.add(makeLabel("Confirm Password *"));
        form.add(styleField(confirmField));
        form.add(makeLabel("Bio (optional)"));
        form.add(new JScrollPane(bioArea));

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerBtn = makeButton("Create Account", new Color(30, 140, 80));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> handleRegister());

        JButton backLink = new JButton("Already have an account? Sign In");
        backLink.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backLink.setForeground(new Color(40, 100, 200));
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        backLink.addActionListener(e -> {
            clearFields();
            mainFrame.showPanel(MainFrame.PANEL_LOGIN);
        });

        card.add(title);
        card.add(form);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(backLink);

        add(card);
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleRegister() {
        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());
        String bio      = bioArea.getText().trim();

        // Check passwords match before sending to service
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        String error = userService.register(name, email, password, bio);

        if (error != null) {
            showError(error);
        } else {
            clearFields();
            JOptionPane.showMessageDialog(mainFrame,
                    "Account created successfully! Please sign in.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            mainFrame.showPanel(MainFrame.PANEL_LOGIN);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void showError(String msg) { errorLabel.setText(msg); }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmField.setText("");
        bioArea.setText("");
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
