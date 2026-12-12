
package gui;

import javax.swing.*;

import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;
import managers.RequestManager;

import models.RequestType;
import models.User;

import java.awt.*;
import java.util.List;

public class LoginFrame extends JFrame {

    private UserManager userManager;
    private AuthenticationManager authManager;
    private AuthorizationManager authzManager;
    private TaskManager taskManager;
    private RequestManager requestManager;
    private List<RequestType> requestTypes;

    private JTextField idField;
    private JPasswordField passwordField;

    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color BLUE = new Color(36, 110, 180);
    private final Color TEXT = new Color(36, 54, 75);

    public LoginFrame(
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

        setTitle("Maintenance System - Login");
        setSize(1040, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND);

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        formPanel.setPreferredSize(new Dimension(450, 370));
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );
        formPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Maintenance System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel idLabel = new JLabel("User ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 13));
        idLabel.setForeground(TEXT);

        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));
        passwordLabel.setForeground(TEXT);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setBackground(BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        formPanel.add(title);
        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(loginButton);

        mainPanel.add(formPanel);
        add(mainPanel);

        loginButton.addActionListener(e -> login());

        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {

        try {

            int userId = Integer.parseInt(idField.getText().trim());

            String password =
                    new String(passwordField.getPassword());

            boolean success = authManager.login(userId, password);

            if (!success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid ID or Password!",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            User currentUser = authManager.getLoggedInUser();

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome " + currentUser.getName()
            );

            dispose();

            String role = currentUser.getClass().getSimpleName();

            new MainWindow(
                    currentUser.getName(),
                    role,
                    userManager,
                    authManager,
                    authzManager,
                    taskManager,
                    requestManager,
                    requestTypes
            ).setVisible(true);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid User ID!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
