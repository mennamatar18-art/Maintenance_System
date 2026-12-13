
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.TitledBorder;

import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;

import models.Admin;
import models.Employee;
import models.Supervisor;
import models.Technician;
import models.User;

import java.awt.*;

public class AdminFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;
    private TaskManager taskManager;

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField phoneField;
    private JTextField searchField;

    private JComboBox<String> roleBox;

    private JTable userTable;
    private DefaultTableModel tableModel;

    // Application Colors
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color BLUE = new Color(36, 110, 180);
    private final Color WHITE = Color.WHITE;
    private final Color HEADER = new Color(230, 235, 242);
    private final Color TEXT = new Color(36, 54, 75);
    private final Color SELECTED = new Color(215, 230, 245);

    public AdminFrame(
            UserManager userManager,
            AuthenticationManager authManager,
            AuthorizationManager authzManager,
            TaskManager taskManager) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;
        this.taskManager = taskManager;

        // Check Admin Authorization
        User currentUser = authManager.getLoggedInUser();

//        if (!authzManager.canManageUsers(currentUser)) {
//            JOptionPane.showMessageDialog(this, "Access Denied!");
//            dispose();
//            return;
//        }

        setTitle("User Management");
        setSize(1040, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        // Top Section
        JPanel topSection = new JPanel();
        topSection.setLayout(
                new BoxLayout(topSection, BoxLayout.Y_AXIS)
        );
        topSection.setBackground(BACKGROUND);

        // User Information Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 15, 12));
        formPanel.setBackground(WHITE);
        formPanel.setBorder(createSectionBorder("User Information"));

        // Fields
        idField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        phoneField = new JTextField();

        roleBox = new JComboBox<>(new String[]{
            "Employee",
            "Technician",
            "Supervisor",
            "Admin"
        });

        // Field Styling
        JTextField[] fields = {
            idField, nameField, emailField, phoneField
        };

        for (JTextField field : fields) {
            styleField(field);
        }

        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));
        passwordField.setBackground(WHITE);

        roleBox.setFont(new Font("Arial", Font.PLAIN, 14));
        roleBox.setBackground(WHITE);

        // Labels
        addFormLabel(formPanel, "User ID:");
        formPanel.add(idField);

        addFormLabel(formPanel, "Name:");
        formPanel.add(nameField);

        addFormLabel(formPanel, "Email:");
        formPanel.add(emailField);

        addFormLabel(formPanel, "Password:");
        formPanel.add(passwordField);

        addFormLabel(formPanel, "Phone:");
        formPanel.add(phoneField);

        addFormLabel(formPanel, "Role:");
        formPanel.add(roleBox);

        formPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 170)
        );

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        buttonsPanel.setBackground(BACKGROUND);

        JButton addButton = createButton("Add");
        JButton updateButton = createButton("Update");
        JButton deleteButton = createButton("Delete");
        JButton clearButton = createButton("Clear");

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        // Search Panel
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8)
        );
        searchPanel.setBackground(BACKGROUND);

        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(250, 32));
        styleField(searchField);

        JButton searchButton = createButton("Search");
        JButton showAllButton = createButton("Show All");

        JLabel searchLabel = new JLabel("Search by ID:");
        styleLabel(searchLabel);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        topSection.add(formPanel);
        topSection.add(buttonsPanel);
        topSection.add(searchPanel);

        // Users Table
        String[] columns = {
            "ID", "Name", "Email", "Phone", "Role"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setRowHeight(28);
        userTable.setFont(new Font("Arial", Font.PLAIN, 12));
        userTable.setForeground(TEXT);
        userTable.setBackground(WHITE);
        userTable.setSelectionBackground(SELECTED);
        userTable.setSelectionForeground(TEXT);
        userTable.setGridColor(HEADER);
        userTable.setShowGrid(true);

        JTableHeader tableHeader = userTable.getTableHeader();
        tableHeader.setFont(new Font("Arial", Font.BOLD, 12));
        tableHeader.setBackground(HEADER);
        tableHeader.setForeground(TEXT);
        tableHeader.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBackground(WHITE);
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBorder(createSectionBorder("Users List"));

        // Bottom Buttons
        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 20, 8)
        );
        bottomPanel.setBackground(BACKGROUND);

        JButton profileButton = createButton("My Profile");
        JButton logoutButton = createButton("Logout");

        bottomPanel.add(profileButton);
        bottomPanel.add(logoutButton);

        // Add Sections to Main Panel
        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
        clearButton.addActionListener(e -> clearFields());

        searchButton.addActionListener(e -> searchUser());

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        profileButton.addActionListener(e -> openProfile());
        logoutButton.addActionListener(e -> logout());

        // Select User from Table
        userTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && userTable.getSelectedRow() != -1) {

                int row = userTable.getSelectedRow();

                idField.setText(
                        tableModel.getValueAt(row, 0).toString());

                nameField.setText(
                        tableModel.getValueAt(row, 1).toString());

                emailField.setText(
                        tableModel.getValueAt(row, 2).toString());

                phoneField.setText(
                        tableModel.getValueAt(row, 3).toString());

                roleBox.setSelectedItem(
                        tableModel.getValueAt(row, 4).toString());

                roleBox.setEnabled(false);
            }
        });

        refreshTable();
    }

    // Styling Methods

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(TEXT);
    }

    private void addFormLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        styleLabel(label);
        panel.add(label);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(BLUE);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(110, 34));

        return button;
    }

    private TitledBorder createSectionBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(HEADER),
                title
        );

        border.setTitleFont(new Font("Arial", Font.BOLD, 13));
        border.setTitleColor(TEXT);

        return border;
    }

    // Add User
    private void addUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!");
                return;
            }

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String phone = phoneField.getText().trim();

            String role = (String) roleBox.getSelectedItem();

            if (name.isBlank() || email.isBlank()
                    || password.isBlank() || phone.isBlank()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all fields!");
                return;
            }

            User user;

            switch (role) {

                case "Admin":
                    user = new Admin(id, name, email, password, phone);
                    break;

                case "Technician":
                    user = new Technician(id, name, email, password, phone);
                    break;

                case "Supervisor":
                    user = new Supervisor(id, name, email, password, phone);
                    break;

                default:
                    user = new Employee(id, name, email, password, phone);
            }

            if (userManager.addUser(user)) {

                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(
                        this, "User added successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this, "Could not add user!");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "User ID must be a number!");
        }
    }

    // Update User
    private void updateUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!");
                return;
            }

            if (nameField.getText().isBlank()
                    || emailField.getText().isBlank()
                    || phoneField.getText().isBlank()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all fields!");
                return;
            }

            boolean updated = userManager.updateUser(
                    id,
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim());

            if (updated) {

                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(
                        this, "User updated successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this, "User not found!");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!");
        }
    }

    // Delete User
    private void deleteUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this user?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {

                if (userManager.deleteUser(id)) {

                    refreshTable();
                    clearFields();

                } else {

                    JOptionPane.showMessageDialog(
                            this, "User not found!");
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!");
        }
    }

    // Search User
    private void searchUser() {

        try {

            int id = Integer.parseInt(searchField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!");
                return;
            }

            User user = userManager.searchUser(id);

            tableModel.setRowCount(0);

            if (user != null) {
                addRow(user);
            } else {
                JOptionPane.showMessageDialog(
                        this, "User not found!");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!");
        }
    }

    // Refresh Table
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (User user : userManager.getAllUsers()) {
            addRow(user);
        }
    }

    // Add User to Table
    private void addRow(User user) {

        String role;

        if (user instanceof Admin) {
            role = "Admin";

        } else if (user instanceof Technician) {
            role = "Technician";

        } else if (user instanceof Supervisor) {
            role = "Supervisor";

        } else {
            role = "Employee";
        }

        tableModel.addRow(new Object[]{
            user.getUserId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            role
        });
    }

    // Clear Fields
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        phoneField.setText("");

        roleBox.setSelectedIndex(0);
        roleBox.setEnabled(true);

        userTable.clearSelection();
    }

    // Open My Profile
    private void openProfile() {

        setVisible(false);

        new ProfileFrame(
                userManager,
                authManager,
                authzManager,
                taskManager,
                () -> setVisible(true)
        ).setVisible(true);
    }

    // Logout
    private void logout() {

        JOptionPane.showMessageDialog(
                this,
                "Please use the Logout button in the main window."
        );
    }
}
