
package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.TaskManager;
import managers.UserManager;
import managers.RequestManager;

import models.User;
import models.RequestType;

import utils.FileManager;

public class MainWindow extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;
    private TaskManager taskManager;
    private RequestManager requestManager;

    private User currentUser;
    private List<RequestType> requestTypes;

    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);

    private List<String> savedNotes;
    private List<JButton> navButtons = new ArrayList<>();

    private final Color bgColor = new Color(241, 245, 249);
    private final Color sidebarColor = new Color(30, 41, 59);
    private final Color sidebarHoverColor = new Color(51, 65, 85);
    private final Color activeNavColor = new Color(37, 99, 235);
    private final Color logoutColor = new Color(220, 38, 38);
    private final Color cardBorder = new Color(203, 213, 225);

    public MainWindow(
            String username,
            String role,
            UserManager userManager,
            AuthenticationManager authManager,
            AuthorizationManager authzManager,
            TaskManager taskManager,
            RequestManager requestManager,
            List<RequestType> requestTypes
    ) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;
        this.taskManager = taskManager;
        this.requestManager = requestManager;
        this.requestTypes = requestTypes;

        this.currentUser = authManager.getLoggedInUser();

        savedNotes = FileManager.loadList("data/activity_log.txt");

        if (savedNotes == null) {
            savedNotes = new ArrayList<>();
        }

        savedNotes.add(username + " (" + role + ") logged in.");

        FileManager.saveList("data/activity_log.txt", savedNotes);

        setTitle("Maintenance & Service Request Management System - " + username);
        setSize(1040, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);

        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 2, 0, activeNavColor
                ),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel appTitle = new JLabel(
                "Maintenance & Service Request Management System"
        );

        appTitle.setFont(new Font("Arial", Font.BOLD, 17));

        JLabel userBadge = new JLabel(
                "  " + username + " (" + role + ")  "
        );

        userBadge.setFont(new Font("Arial", Font.BOLD, 12));
        userBadge.setForeground(Color.WHITE);
        userBadge.setBackground(activeNavColor);
        userBadge.setOpaque(true);
        userBadge.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        topBar.add(appTitle, BorderLayout.WEST);
        topBar.add(userBadge, BorderLayout.EAST);

        JPanel sidebar = new JPanel(new GridLayout(7, 1, 8, 8));

        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(230, 0));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(15, 12, 15, 12)
        );

        JButton btnHome = createNavButton("Home / Overview", false);
        JButton btnAdmin = createNavButton("Admin Module", false);
        JButton btnRequests = createNavButton("Requests Module", false);
        JButton btnTasks = createNavButton("Tasks Module", false);
        JButton btnReports = createNavButton("Reports Module", false);
        JButton btnProfile = createNavButton("My Profile", false);
        JButton btnLogout = createNavButton("Logout", true);

        boolean isAdmin =
                authzManager.canManageUsers(currentUser)
                || "Admin".equalsIgnoreCase(role);

        btnAdmin.setEnabled(isAdmin);

        navButtons.add(btnHome);
        navButtons.add(btnAdmin);
        navButtons.add(btnRequests);
        navButtons.add(btnTasks);
        navButtons.add(btnReports);
        navButtons.add(btnProfile);

        sidebar.add(btnHome);
        sidebar.add(btnAdmin);
        sidebar.add(btnRequests);
        sidebar.add(btnTasks);
        sidebar.add(btnReports);
        sidebar.add(btnProfile);
        sidebar.add(btnLogout);

        setActiveButton(btnHome);

        JPanel workspaceWrapper = new JPanel(new BorderLayout());

        workspaceWrapper.setBackground(bgColor);

        workspaceWrapper.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        contentPanel.setOpaque(false);

        contentPanel.add(
                createHomePanel(username, role),
                "HOME"
        );

        contentPanel.add(
                createAdminTabPanel(),
                "ADMIN"
        );

        // Maintenance Request GUI connected with RequestManager and TaskManager
        contentPanel.add(
                new MaintenanceGUI(
                        requestManager,
                        requestTypes,
                        String.valueOf(currentUser.getUserId()),
                        taskManager
                ),
                "REQUESTS"
        );

        // Task GUI
        contentPanel.add(
                new TaskAssignmentGUI(taskManager),
                "TASKS"
        );

        contentPanel.add(
                createPlaceholder(
                        "Reporting Module (Request, Technician, Workload, Completion Time)",
                        new Color(5, 150, 105)
                ),
                "REPORTS"
        );

        contentPanel.add(
                createProfileTabPanel(),
                "PROFILE"
        );

        workspaceWrapper.add(contentPanel, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());

        statusBar.setBackground(new Color(226, 232, 240));

        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, cardBorder
                ),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));

        JLabel statusLbl = new JLabel(
                "System GUI & File Handling & Integration | Ready"
        );

        JLabel fileLbl = new JLabel(
                "Storage: data/activity_log.txt"
        );

        statusBar.add(statusLbl, BorderLayout.WEST);
        statusBar.add(fileLbl, BorderLayout.EAST);

        btnHome.addActionListener(e -> {
            setActiveButton(btnHome);
            cardLayout.show(contentPanel, "HOME");
        });

        btnAdmin.addActionListener(e -> {
            setActiveButton(btnAdmin);
            cardLayout.show(contentPanel, "ADMIN");
        });

        btnRequests.addActionListener(e -> {
            setActiveButton(btnRequests);
            cardLayout.show(contentPanel, "REQUESTS");
        });

        btnTasks.addActionListener(e -> {
            setActiveButton(btnTasks);
            cardLayout.show(contentPanel, "TASKS");
        });

        btnReports.addActionListener(e -> {
            setActiveButton(btnReports);
            cardLayout.show(contentPanel, "REPORTS");
        });

        btnProfile.addActionListener(e -> {
            setActiveButton(btnProfile);
            cardLayout.show(contentPanel, "PROFILE");
        });

        btnLogout.addActionListener(e -> {

            savedNotes.add(username + " logged out.");

            FileManager.saveList(
                    "data/activity_log.txt",
                    savedNotes
            );

            authManager.logout();

            dispose();

            new LoginFrame(
                    userManager,
                    authManager,
                    authzManager,
                    taskManager,
                    requestManager,
                    requestTypes
            ).setVisible(true);
        });

        add(topBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(workspaceWrapper, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createAdminTabPanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));

        panel.setOpaque(false);

        AdminFrame adminFrame = new AdminFrame(
                userManager,
                authManager,
                authzManager,
                taskManager
        );

        Container content = adminFrame.getContentPane();

        adminFrame.dispose();

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProfileTabPanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));

        panel.setOpaque(false);

        ProfileFrame profileFrame = new ProfileFrame(
                userManager,
                authManager,
                authzManager,
                taskManager,
                null
        );

        Container content = profileFrame.getContentPane();

        profileFrame.dispose();

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JButton createNavButton(String text, boolean isLogout) {

        JButton btn = new JButton(text);

        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);

        btn.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (isLogout) {

            btn.setBackground(logoutColor);
            btn.setForeground(new Color(254, 202, 202));

        } else {

            btn.setBackground(sidebarColor);
            btn.setForeground(new Color(226, 232, 240));

            btn.addMouseListener(new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {

                    if (btn.isEnabled()
                            && !btn.getBackground().equals(activeNavColor)) {

                        btn.setBackground(sidebarHoverColor);
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {

                    if (btn.isEnabled()
                            && !btn.getBackground().equals(activeNavColor)) {

                        btn.setBackground(sidebarColor);
                    }
                }
            });
        }

        return btn;
    }

    private void setActiveButton(JButton activeBtn) {

        for (JButton btn : navButtons) {

            btn.setBackground(sidebarColor);
            btn.setForeground(new Color(226, 232, 240));
        }

        activeBtn.setBackground(activeNavColor);
        activeBtn.setForeground(Color.WHITE);
    }

    private JPanel createStatCard(
            String title,
            String value,
            String subtitle,
            Color accentColor
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 6));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        4, 1, 1, 1, accentColor
                ),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.BOLD, 22));
        valueLbl.setForeground(accentColor);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Arial", Font.PLAIN, 11));

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 2));

        body.setOpaque(false);
        body.add(valueLbl);
        body.add(subLbl);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        return card;
    }

    private JPanel createHomePanel(String username, String role) {

        JPanel panel = new JPanel(new BorderLayout(14, 14));

        panel.setOpaque(false);

        JPanel topSection = new JPanel(new BorderLayout(12, 12));

        topSection.setOpaque(false);

        JPanel welcomeCard = new JPanel(new GridLayout(2, 1, 0, 4));

        welcomeCard.setBackground(new Color(239, 246, 255));

        welcomeCard.setBorder(BorderFactory.createEmptyBorder(
                12, 16, 12, 16
        ));

        JLabel welcomeLbl = new JLabel(
                "Welcome, " + username + " — Role: " + role
        );

        welcomeLbl.setFont(new Font("Arial", Font.BOLD, 17));

        JLabel subLbl = new JLabel(
                "Integrated System Dashboard & Module Coordination"
        );

        welcomeCard.add(welcomeLbl);
        welcomeCard.add(subLbl);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));

        statsRow.setOpaque(false);

        statsRow.add(createStatCard(
                "Active Requests",
                String.valueOf(requestManager.getAllRequests().size()),
                "Current Requests",
                new Color(37, 99, 235)
        ));

        statsRow.add(createStatCard(
                "Assigned Tasks",
                String.valueOf(taskManager.getAllAssignments().size()),
                "Current Assignments",
                new Color(217, 119, 6)
        ));

        statsRow.add(createStatCard(
                "System Status",
                "Connected",
                "File Storage Active",
                new Color(22, 163, 74)
        ));

        topSection.add(welcomeCard, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.CENTER);

        JPanel logCard = new JPanel(new BorderLayout(8, 8));

        logCard.setBackground(Color.WHITE);

        logCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel logTitle = new JLabel("Saved Activity Log");

        logTitle.setFont(new Font("Arial", Font.BOLD, 13));

        JTextArea area = new JTextArea();

        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();

        for (String line : savedNotes) {
            sb.append("- ").append(line).append("\n");
        }

        area.setText(sb.toString());

        logCard.add(logTitle, BorderLayout.NORTH);
        logCard.add(new JScrollPane(area), BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(logCard, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPlaceholder(String text, Color accentColor) {

        JPanel card = new JPanel(new GridBagLayout());

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        4, 1, 1, 1, accentColor
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lbl = new JLabel(text);

        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(accentColor);

        card.add(lbl);

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setOpaque(false);

        wrapper.add(card, BorderLayout.CENTER);

        return wrapper;
    }
}
