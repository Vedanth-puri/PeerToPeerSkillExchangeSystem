package ui;

import util.Constants;

import javax.swing.*;
import java.awt.*;

/**
 * The main application window.
 * Uses CardLayout to swap between all panels without opening new windows.
 * Every panel holds a reference to this frame so it can trigger navigation.
 */
public class MainFrame extends JFrame {

    // ─── Panel Name Constants ─────────────────────────────────────────────────
    // Used as keys in CardLayout to switch between screens.

    public static final String PANEL_LOGIN        = "LOGIN";
    public static final String PANEL_REGISTER     = "REGISTER";
    public static final String PANEL_DASHBOARD    = "DASHBOARD";
    public static final String PANEL_EDIT_PROFILE = "EDIT_PROFILE";
    public static final String PANEL_SKILLS       = "SKILLS";
    public static final String PANEL_SEARCH       = "SEARCH";
    public static final String PANEL_REQUESTS     = "REQUESTS";
    public static final String PANEL_RATINGS      = "RATINGS";
    public static final String PANEL_HISTORY      = "HISTORY";

    // ─── Fields ───────────────────────────────────────────────────────────────

    private CardLayout   cardLayout;   // Manages which panel is currently visible
    private JPanel       cardPanel;    // Container that holds all panels

    // Panel references — kept so they can be refreshed before showing
    private LoginPanel        loginPanel;
    private RegisterPanel     registerPanel;
    private DashboardPanel    dashboardPanel;
    private EditProfilePanel  editProfilePanel;
    private ManageSkillsPanel manageSkillsPanel;
    private SearchUsersPanel  searchUsersPanel;
    private RequestsPanel     requestsPanel;
    private RatingsPanel      ratingsPanel;
    private HistoryPanel      historyPanel;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public MainFrame() {
        setupFrame();
        setupPanels();
        showPanel(PANEL_LOGIN);   // Always start on the login screen
    }

    // ─── Frame Setup ──────────────────────────────────────────────────────────

    private void setupFrame() {
        setTitle(Constants.APP_TITLE + " " + Constants.APP_VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null);   // Center on screen
    }

    // ─── Panel Registration ───────────────────────────────────────────────────

    /**
     * Creates all panels and adds them to the CardLayout container.
     * Each panel is added once; they are reused for the life of the app.
     */
    private void setupPanels() {
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);

        loginPanel        = new LoginPanel(this);
        registerPanel     = new RegisterPanel(this);
        dashboardPanel    = new DashboardPanel(this);
        editProfilePanel  = new EditProfilePanel(this);
        manageSkillsPanel = new ManageSkillsPanel(this);
        searchUsersPanel  = new SearchUsersPanel(this);
        requestsPanel     = new RequestsPanel(this);
        ratingsPanel      = new RatingsPanel(this);
        historyPanel      = new HistoryPanel(this);

        cardPanel.add(loginPanel,        PANEL_LOGIN);
        cardPanel.add(registerPanel,     PANEL_REGISTER);
        cardPanel.add(dashboardPanel,    PANEL_DASHBOARD);
        cardPanel.add(editProfilePanel,  PANEL_EDIT_PROFILE);
        cardPanel.add(manageSkillsPanel, PANEL_SKILLS);
        cardPanel.add(searchUsersPanel,  PANEL_SEARCH);
        cardPanel.add(requestsPanel,     PANEL_REQUESTS);
        cardPanel.add(ratingsPanel,      PANEL_RATINGS);
        cardPanel.add(historyPanel,      PANEL_HISTORY);

        add(cardPanel);
    }

    // ─── Navigation ───────────────────────────────────────────────────────────

    /**
     * Switches the visible panel to the one with the given name.
     * Also calls refresh() on the target panel so it shows current data.
     *
     * @param panelName One of the PANEL_* constants defined above
     */
    public void showPanel(String panelName) {
        // Refresh the target panel before showing it
        switch (panelName) {
            case PANEL_DASHBOARD:    dashboardPanel.refresh();    break;
            case PANEL_EDIT_PROFILE: editProfilePanel.refresh();  break;
            case PANEL_SKILLS:       manageSkillsPanel.refresh(); break;
            case PANEL_SEARCH:       searchUsersPanel.refresh();  break;
            case PANEL_REQUESTS:     requestsPanel.refresh();     break;
            case PANEL_RATINGS:      ratingsPanel.refresh();      break;
            case PANEL_HISTORY:      historyPanel.refresh();      break;
            default: break;
        }

        cardLayout.show(cardPanel, panelName);
    }

    // ─── Entry Point ──────────────────────────────────────────────────────────

    public static void main(String[] args) {
        // Run on the Event Dispatch Thread (Swing requirement)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
