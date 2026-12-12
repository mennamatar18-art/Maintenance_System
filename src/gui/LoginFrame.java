package gui;

import javax.swing.*;
import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;
import models.User;
import java.awt.*;

public class LoginFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;
    private TaskManager taskManager;
    private JTextField idField;
    private JPasswordField passwordField;

    public LoginFrame(UserManager userManager,
            AuthenticationManager authManager,
            AuthorizationManager authzManager,
            TaskManager taskManager) {

        this.userManager = userManager;
        this.authManager = authManager;
        this.authzManager = authzManager;
        this.taskManager = taskManager;
        setTitle("Maintenance System - Login");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        formPanel.setPreferredSize(new Dimension(450, 350));
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        formPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 16));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));

        formPanel.add(title);
        formPanel.add(new JLabel("User ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        formPanel.add(loginButton);

        mainPanel.add(formPanel);
        add(mainPanel);

        loginButton.addActionListener(e -> login());
    }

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

            String role = currentUser.getClass().getSimpleName();
            new MainWindow(
                currentUser.getName(),
                role,
                userManager,
                authManager,
                authzManager,
                taskManager
        ).setVisible(true);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid User ID!");
        }
    }
}