/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package managers;

import models.User;

/**
 *
 * @author IT
 */

public class AuthenticationManager {

    private final UserManager userManager;
    private User loggedInUser;

    public AuthenticationManager(UserManager userManager) {
        this.userManager = userManager;
    }

    // Get Logged In User
    public User getLoggedInUser() {
        return loggedInUser;
    }

    // Login
    public boolean login(int userId, String password) {

        // Check if another user is already logged in
        if (loggedInUser != null) {
            System.out.println("Please logout first!");
            return false;
        }

        if (userManager == null) {
            System.out.println("User manager is missing!");
            return false;
        }

        if (password == null) {
            System.out.println("Invalid password!");
            return false;
        }

        User user = userManager.searchUser(userId);

        if (user == null) {
            System.out.println("User not found!");
            return false;
        }

        if (user.getPassword().equals(password)) {

            loggedInUser = user;

            System.out.println("Login successful!");
            return true;
        }

        System.out.println("Incorrect password!");
        return false;
    }

    // Logout
    public boolean logout() {

        if (loggedInUser == null) {
            System.out.println("No user is currently logged in!");
            return false;
        }

        loggedInUser = null;

        System.out.println("Logout successful!");
        return true;
    }
}
