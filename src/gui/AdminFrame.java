/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance;

/**
 *
 * @author IT
 */

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField phoneField;
    private JTextField searchField;

    private JComboBox<String> roleBox;

    private JTable userTable;
    private DefaultTableModel tableModel;

    public AdminFrame(UserManager userManager,
                      AuthenticationManager authManager,
                      AuthorizationManager authzManager) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;

        // Check Admin Authorization
        User currentUser = authManager.getLoggedInUser();

        if (!authzManager.canManageUsers(currentUser)) {
            JOptionPane.showMessageDialog(this, "Access Denied!");
            dispose();
            return;
        }

        setTitle("User Management");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );

        contentPanel.setPreferredSize(new Dimension(950, 650));
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // User Information Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 12, 15));

        formPanel.setBorder(
                BorderFactory.createTitledBorder("User Information")
        );

        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(920, 180));
        formPanel.setMaximumSize(new Dimension(920, 180));

        // Fields
        idField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        phoneField = new JTextField();

        roleBox = new JComboBox<>(
                new String[]{
                    "Employee",
                    "Technician",
                    "Supervisor",
                    "Admin"
                }
        );

        // Field Size
        JTextField[] fields = {
            idField, nameField, emailField, phoneField
        };

        for (JTextField field : fields) {
            field.setPreferredSize(new Dimension(200, 32));
            field.setFont(new Font("Arial", Font.PLAIN, 14));
        }

        passwordField.setPreferredSize(new Dimension(200, 32));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));

        roleBox.setPreferredSize(new Dimension(200, 32));

        // Add Form Components
        formPanel.add(new JLabel("User ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Role:"));
        formPanel.add(roleBox);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        buttonsPanel.setBackground(new Color(245, 247, 250));

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        // Search Panel
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        searchPanel.setBackground(new Color(245, 247, 250));

        searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(220, 32));

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search by ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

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
        userTable.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setPreferredSize(new Dimension(920, 240));
        scrollPane.setMaximumSize(new Dimension(920, 240));

        // Bottom Buttons
        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        bottomPanel.setBackground(new Color(245, 247, 250));

        JButton profileButton = new JButton("My Profile");
        JButton logoutButton = new JButton("Logout");

        bottomPanel.add(profileButton);
        bottomPanel.add(logoutButton);

        // Add Everything to Content Panel
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        searchPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(formPanel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(buttonsPanel);
        contentPanel.add(searchPanel);
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(bottomPanel);

        // Center Content
        mainPanel.add(contentPanel);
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
                        tableModel.getValueAt(row, 0).toString()
                );

                nameField.setText(
                        tableModel.getValueAt(row, 1).toString()
                );

                emailField.setText(
                        tableModel.getValueAt(row, 2).toString()
                );

                phoneField.setText(
                        tableModel.getValueAt(row, 3).toString()
                );

                roleBox.setSelectedItem(
                        tableModel.getValueAt(row, 4).toString()
                );

                // Role cannot be changed while updating
                roleBox.setEnabled(false);
            }
        });

        refreshTable();
    }

    // Add User
    private void addUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!"
                );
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
                        this, "Please fill all fields!"
                );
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
                        this, "User added successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this, "Could not add user!"
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "User ID must be a number!"
            );
        }
    }

    // Update User
    private void updateUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!"
                );
                return;
            }

            if (nameField.getText().isBlank()
                    || emailField.getText().isBlank()
                    || phoneField.getText().isBlank()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all fields!"
                );
                return;
            }

            boolean updated = userManager.updateUser(
                    id,
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim()
            );

            if (updated) {

                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(
                        this, "User updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this, "User not found!"
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!"
            );
        }
    }

    // Delete User
    private void deleteUser() {

        try {

            int id = Integer.parseInt(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!"
                );
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this user?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                if (userManager.deleteUser(id)) {

                    refreshTable();
                    clearFields();

                } else {

                    JOptionPane.showMessageDialog(
                            this, "User not found!"
                    );
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!"
            );
        }
    }

    // Search User
    private void searchUser() {

        try {

            int id = Integer.parseInt(searchField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(
                        this, "User ID must be positive!"
                );
                return;
            }

            User user = userManager.searchUser(id);

            tableModel.setRowCount(0);

            if (user != null) {

                addRow(user);

            } else {

                JOptionPane.showMessageDialog(
                        this, "User not found!"
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid User ID!"
            );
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

        // Enable Role selection again for adding users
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
                () -> setVisible(true)
                ).setVisible(true);
    }

    // Logout
    private void logout() {

        authManager.logout();
        dispose();

        new LoginFrame(
                userManager,
                authManager,
                authzManager
        ).setVisible(true);
    }
}

