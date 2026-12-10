/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package managers;

/**
 *
 * @author IT
 */

import java.util.ArrayList;

import models.User;

public class UserManager {

    private ArrayList<User> users = new ArrayList<>();

    // Add User
    public boolean addUser(User user) {

        if (user == null) {
            System.out.println("Invalid user!");
            return false;
        }

        if (searchUser(user.getUserId()) != null) {
            System.out.println("User already exists!");
            return false;
        }

        users.add(user);
        System.out.println("User added successfully!");
        return true;
    }

    // Display Users
    public void displayUsers() {

        for (User user : users) {
            System.out.println(user);
        }
    }

    // Count Users
    public int getUsersCount() {
        return users.size();
    }

    // Search User
    public User searchUser(int userId) {

        for (User user : users) {

            if (user.getUserId() == userId) {
                return user;
            }
        }

        return null;
    }

    // Delete User
    public boolean deleteUser(int userId) {

        User user = searchUser(userId);

        if (user != null) {
            users.remove(user);
            System.out.println("User removed successfully!");
            return true;
        }

        System.out.println("Invalid user!");
        return false;
    }

    // Update User (Admin)
    public boolean updateUser(int userId, String newName,
            String newEmail, String newPhone) {

        User user = searchUser(userId);

        if (user != null) {

            user.setName(newName);
            user.setEmail(newEmail);
            user.setPhone(newPhone);

            System.out.println("User updated successfully!");
            return true;
        }

        System.out.println("Invalid user!");
        return false;
    }

    // Update My Profile
    public boolean updateMyProfile(AuthenticationManager authManager,
            String newName, String newEmail, String newPhone) {

        if (authManager == null) {
            System.out.println("Authentication manager is missing!");
            return false;
        }

        User currentUser = authManager.getLoggedInUser();

        if (currentUser == null) {
            System.out.println("Please login first!");
            return false;
        }

        currentUser.setName(newName);
        currentUser.setEmail(newEmail);
        currentUser.setPhone(newPhone);

        System.out.println("Profile updated successfully!");
        return true;
    }

    // Get All Users
    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }

}
