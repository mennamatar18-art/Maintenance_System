
package gui;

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

    // Standard Design Colors
    private final Color bgColor = new Color(245, 247, 250);
    private final Color buttonColor = new Color(36, 110, 180);
    private final Color panelColor = Color.WHITE;

    public ProfileFrame(
            UserManager userManager,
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
        setSize(1040, 640);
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
        mainPanel.setBackground(bgColor);

        // Profile Panel
        JPanel profilePanel = new JPanel(new BorderLayout(15, 20));
        profilePanel.setPreferredSize(new Dimension(550, 430));
        profilePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(230, 235, 242), 1),
                        BorderFactory.createEmptyBorder(30, 35, 30, 35)
                )
        );
        profilePanel.setBackground(panelColor);

        // Title
        JLabel title = new JLabel("My Profile", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(36, 54, 75));

        profilePanel.add(title, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 15, 20));
        formPanel.setBackground(panelColor);

        // User ID
        JTextField idField = new JTextField(
                String.valueOf(currentUser.getUserId()));

        idField.setEditable(false);

        // Other Fields
        nameField = new JTextField(currentUser.getName());
        emailField = new JTextField(currentUser.getEmail());
        phoneField = new JTextField(currentUser.getPhone());

        // Field Font
        JTextField[] fields = {
            idField, nameField, emailField, phoneField
        };

        for (JTextField field : fields) {
            field.setFont(new Font("Arial", Font.PLAIN, 15));
            field.setPreferredSize(new Dimension(200, 32));
        }

        // Labels
        JLabel idLabel = new JLabel("User ID:");
        JLabel nameLabel = new JLabel("Name:");
        JLabel emailLabel = new JLabel("Email:");
        JLabel phoneLabel = new JLabel("Phone:");

        JLabel[] labels = {
            idLabel, nameLabel, emailLabel, phoneLabel
        };

        for (JLabel label : labels) {
            label.setFont(new Font("Arial", Font.BOLD, 13));
            label.setForeground(new Color(36, 54, 75));
        }

        // Add Fields
        formPanel.add(idLabel);
        formPanel.add(idField);

        formPanel.add(nameLabel);
        formPanel.add(nameField);

        formPanel.add(emailLabel);
        formPanel.add(emailField);

        formPanel.add(phoneLabel);
        formPanel.add(phoneField);

        profilePanel.add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        buttonsPanel.setBackground(panelColor);

        JButton updateButton = createButton("Update Profile");
        JButton logoutButton = createButton("Logout");

        buttonsPanel.add(updateButton);
        buttonsPanel.add(logoutButton);

        // Back Button
        if (onBack != null) {

            JButton backButton = createButton("Back");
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

    // Create Standard Button
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(
                BorderFactory.createEmptyBorder(8, 15, 8, 15));

        return button;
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

        JOptionPane.showMessageDialog(
                this,
                "Please use the Logout button in the main window."
        );
    }
}
