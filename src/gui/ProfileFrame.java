package gui;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author IT
 */

import javax.swing.*;

import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;
import models.User;

import java.awt.*;

public class ProfileFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;
    private TaskManager taskManager;
    private Runnable onBack;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;

    public ProfileFrame(UserManager userManager,
            AuthenticationManager authManager,
            AuthorizationManager authzManager,
            TaskManager taskManager,
            Runnable onBack) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;
        this.taskManager = taskManager;
        this.onBack = onBack;

        setTitle("My Profile");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Check Logged In User
        User currentUser = authManager.getLoggedInUser();

        if (currentUser == null) {
            JOptionPane.showMessageDialog(
                    this, "Please login first!");
            dispose();
            return;
        }

        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Profile Panel
        JPanel profilePanel = new JPanel(new BorderLayout(15, 20));
        profilePanel.setPreferredSize(new Dimension(550, 430));
        profilePanel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35));
        profilePanel.setBackground(Color.WHITE);

        // Title
        JLabel title = new JLabel("My Profile", SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 26));

        profilePanel.add(title, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 15, 20));
        formPanel.setBackground(Color.WHITE);

        // User ID
        JTextField idField = new JTextField(
                String.valueOf(currentUser.getUserId()));
        // id not Updated
        idField.setEditable(false);

        // Other Fields
        nameField = new JTextField(currentUser.getName());
        emailField = new JTextField(currentUser.getEmail());
        phoneField = new JTextField(currentUser.getPhone());

        // Field Font
        idField.setFont(new Font("Arial", Font.PLAIN, 15));
        nameField.setFont(new Font("Arial", Font.PLAIN, 15));
        emailField.setFont(new Font("Arial", Font.PLAIN, 15));
        phoneField.setFont(new Font("Arial", Font.PLAIN, 15));

        // Add Fields
        formPanel.add(new JLabel("User ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        profilePanel.add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        buttonsPanel.setBackground(Color.WHITE);

        JButton updateButton = new JButton("Update Profile");
        JButton logoutButton = new JButton("Logout");

        buttonsPanel.add(updateButton);
        buttonsPanel.add(logoutButton);

        // Back Button
        if (onBack != null) {

            JButton backButton = new JButton("Back");
            buttonsPanel.add(backButton);

            backButton.addActionListener(e -> {
                dispose();
                this.onBack.run();
            });
        }

        profilePanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Center Profile Panel
        mainPanel.add(profilePanel);

        add(mainPanel);

        // Button Actions
        updateButton.addActionListener(e -> updateProfile());

        logoutButton.addActionListener(e -> logout());
    }

    // Update My Profile
    private void updateProfile() {

        if (nameField.getText().isBlank()
                || emailField.getText().isBlank()
                || phoneField.getText().isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all fields!");
            return;
        }

        boolean updated = userManager.updateMyProfile(
                authManager,
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim());

        if (updated) {
            JOptionPane.showMessageDialog(
                    this,
                    "Profile updated successfully!");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not update profile!");
        }
    }

    // Logout
    private void logout() {

        authManager.logout();
        dispose();

        new LoginFrame(
                userManager,
                authManager,
                authzManager,
                taskManager
        ).setVisible(true);
    }
}
