package ui;

import model.User;
import service.SkillService;
import util.ApplicationData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Manage Skills screen.
 * Lets the user add or remove skills they want to teach or learn.
 * Two side-by-side lists — Teach and Learn — with add/remove controls.
 */
public class ManageSkillsPanel extends JPanel {

    private MainFrame       mainFrame;
    private SkillService    skillService;
    private ApplicationData appData;

    // ─── Teach Side ───────────────────────────────────────────────────────────

    private DefaultListModel<String> teachModel;
    private JList<String>            teachList;
    private JTextField               teachNameField;
    private JTextField               teachCategoryField;
    private JLabel                   teachError;

    // ─── Learn Side ───────────────────────────────────────────────────────────

    private DefaultListModel<String> learnModel;
    private JList<String>            learnList;
    private JTextField               learnNameField;
    private JLabel                   learnError;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public ManageSkillsPanel(MainFrame mainFrame) {
        this.mainFrame    = mainFrame;
        this.skillService = new SkillService();
        this.appData      = ApplicationData.getInstance();
        buildUI();
    }

    // ─── UI Construction ──────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        add(makeHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setBackground(new Color(245, 247, 250));
        body.setBorder(new EmptyBorder(18, 24, 24, 24));
        body.add(buildTeachCard());
        body.add(buildLearnCard());

        add(body, BorderLayout.CENTER);
    }

    private JPanel makeHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(30, 50, 90));
        h.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("Manage My Skills");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);

        JButton back = new JButton("Back to Dashboard");
        back.setBackground(new Color(60, 80, 120));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);
        back.setBorderPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_DASHBOARD));

        h.add(title, BorderLayout.WEST);
        h.add(back, BorderLayout.EAST);
        return h;
    }

    // ─── Teach Card ───────────────────────────────────────────────────────────

    private JPanel buildTeachCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, new Color(40, 120, 200)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 215, 220)),
                        new EmptyBorder(18, 18, 18, 18)
                )
        ));

        JLabel heading = new JLabel("Skills I Can Teach");
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setForeground(new Color(40, 120, 200));

        // List
        teachModel = new DefaultListModel<>();
        teachList  = new JList<>(teachModel);
        teachList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        teachList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(teachList);
        scroll.setPreferredSize(new Dimension(0, 180));

        // Add form
        teachNameField     = new JTextField();
        teachCategoryField = new JTextField();

        JPanel addForm = new JPanel(new GridLayout(0, 1, 0, 6));
        addForm.setBackground(Color.WHITE);
        addForm.add(makeLabel("Skill Name"));
        addForm.add(styleField(teachNameField));
        addForm.add(makeLabel("Category (e.g. Technology, Music)"));
        addForm.add(styleField(teachCategoryField));

        JButton addBtn = makeButton("Add Skill", new Color(40, 120, 200));
        addBtn.addActionListener(e -> handleAddTeach());

        JButton removeBtn = makeButton("Remove Selected", new Color(180, 50, 50));
        removeBtn.addActionListener(e -> handleRemoveTeach());

        teachError = new JLabel(" ");
        teachError.setForeground(new Color(200, 50, 50));
        teachError.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(addBtn);
        btnRow.add(removeBtn);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(Color.WHITE);
        south.add(addForm, BorderLayout.CENTER);
        south.add(teachError, BorderLayout.NORTH);
        south.add(btnRow, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    // ─── Learn Card ───────────────────────────────────────────────────────────

    private JPanel buildLearnCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, new Color(30, 140, 80)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 215, 220)),
                        new EmptyBorder(18, 18, 18, 18)
                )
        ));

        JLabel heading = new JLabel("Skills I Want to Learn");
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setForeground(new Color(30, 140, 80));

        learnModel = new DefaultListModel<>();
        learnList  = new JList<>(learnModel);
        learnList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        learnList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(learnList);
        scroll.setPreferredSize(new Dimension(0, 180));

        learnNameField = new JTextField();

        JPanel addForm = new JPanel(new GridLayout(0, 1, 0, 6));
        addForm.setBackground(Color.WHITE);
        addForm.add(makeLabel("Skill Name"));
        addForm.add(styleField(learnNameField));

        JButton addBtn = makeButton("Add Skill", new Color(30, 140, 80));
        addBtn.addActionListener(e -> handleAddLearn());

        JButton removeBtn = makeButton("Remove Selected", new Color(180, 50, 50));
        removeBtn.addActionListener(e -> handleRemoveLearn());

        learnError = new JLabel(" ");
        learnError.setForeground(new Color(200, 50, 50));
        learnError.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(addBtn);
        btnRow.add(removeBtn);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(Color.WHITE);
        south.add(addForm, BorderLayout.CENTER);
        south.add(learnError, BorderLayout.NORTH);
        south.add(btnRow, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    public void refresh() {
        User user = appData.getCurrentUser();
        if (user == null) return;

        teachModel.clear();
        for (String s : user.getSkillsToTeach()) teachModel.addElement(s);

        learnModel.clear();
        for (String s : user.getSkillsToLearn()) learnModel.addElement(s);

        teachError.setText(" ");
        learnError.setText(" ");
        teachNameField.setText("");
        teachCategoryField.setText("");
        learnNameField.setText("");
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void handleAddTeach() {
        String name     = teachNameField.getText().trim();
        String category = teachCategoryField.getText().trim();
        String error    = skillService.addSkillToTeach(name, category);
        if (error != null) {
            teachError.setText(error);
        } else {
            teachError.setText(" ");
            teachNameField.setText("");
            teachCategoryField.setText("");
            refresh();
        }
    }

    private void handleRemoveTeach() {
        String selected = teachList.getSelectedValue();
        if (selected == null) {
            teachError.setText("Please select a skill to remove.");
            return;
        }
        String error = skillService.removeSkillToTeach(selected);
        if (error != null) teachError.setText(error);
        else { teachError.setText(" "); refresh(); }
    }

    private void handleAddLearn() {
        String name  = learnNameField.getText().trim();
        String error = skillService.addSkillToLearn(name);
        if (error != null) {
            learnError.setText(error);
        } else {
            learnError.setText(" ");
            learnNameField.setText("");
            refresh();
        }
    }

    private void handleRemoveLearn() {
        String selected = learnList.getSelectedValue();
        if (selected == null) {
            learnError.setText("Please select a skill to remove.");
            return;
        }
        String error = skillService.removeSkillToLearn(selected);
        if (error != null) learnError.setText(error);
        else { learnError.setText(" "); refresh(); }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(new Color(60, 70, 90));
        return l;
    }

    private JTextField styleField(JTextField f) {
        f.setPreferredSize(new Dimension(0, 32));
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
