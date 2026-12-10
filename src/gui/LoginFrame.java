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
import models.User;

import java.awt.*;

public class LoginFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;

    private JTextField idField;
    private JPasswordField passwordField;

    public LoginFrame(UserManager userManager,
            AuthenticationManager authManager,
            AuthorizationManager authzManager) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;

        setTitle("Maintenance System - Login");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);

        // Login Form Panel
        JPanel formPanel = new JPanel(new GridLayout(6, 1, 10, 10));

        formPanel.setPreferredSize(new Dimension(450, 350));

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35));

        formPanel.setBackground(Color.WHITE);

        // Title
        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        // User ID Field
        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 16));

        // Password Field
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));

        // Login Button
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));

        // Add Components
        formPanel.add(title);

        formPanel.add(new JLabel("User ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        formPanel.add(loginButton);

        // Center Form
        mainPanel.add(formPanel);

        add(mainPanel);

        // Login Action
        loginButton.addActionListener(e -> login());
    }

    // Login Method
    private void login() {

        try {

            int userId = Integer.parseInt(idField.getText());

            String password = new String(passwordField.getPassword());

            boolean success = authManager.login(userId, password);

            if (!success) {

                JOptionPane.showMessageDialog(this, "Invalid ID or Password!");

                return;
            }

            User currentUser = authManager.getLoggedInUser();

            JOptionPane.showMessageDialog(this, "Welcome " + currentUser.getName());

            dispose();

            if (authzManager.canManageUsers(currentUser)) {

                new AdminFrame(
                        userManager,
                        authManager,
                        authzManager).setVisible(true);

            } else {

                new ProfileFrame(userManager,
                        authManager,
                        authzManager,
                        null).setVisible(true);
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this, "Please enter a valid User ID!");
        }
    }
}
