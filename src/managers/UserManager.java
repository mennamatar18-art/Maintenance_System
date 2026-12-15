
package managers;

import java.util.ArrayList;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

import models.User;
import models.Admin;
import models.Employee;
import models.Technician;
import models.Supervisor;
import utils.FileManager;

public class UserManager {

    private ArrayList<User> users = new ArrayList<>();

    private final String FILE_NAME = "data/users.txt";

    public UserManager() {
        loadUsers();
    }

    // Encode text safely
    private String encode(String value) {
        if (value == null) {
            value = "";
        }

        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Decode text
    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }

    // Save all users using FileManager
    private void saveUsers() {

        ArrayList<String> lines = new ArrayList<>();

        for (User user : users) {

            String type = user.getClass().getSimpleName();

            String line = type + "|"
                    + user.getUserId() + "|"
                    + encode(user.getName()) + "|"
                    + encode(user.getEmail()) + "|"
                    + encode(user.getPassword()) + "|"
                    + encode(user.getPhone());

            lines.add(line);
        }

        FileManager.saveList(FILE_NAME, lines);

        System.out.println("Users saved: " + users.size());
    }

    // Load users when application starts
    private void loadUsers() {

        users.clear();

        ArrayList<String> lines =
                new ArrayList<>(FileManager.loadList(FILE_NAME));

        for (String line : lines) {

            try {

                String[] data = line.split("\\|", -1);

                if (data.length != 6) {
                    continue;
                }

                String type = data[0];
                int id = Integer.parseInt(data[1]);

                String name = decode(data[2]);
                String email = decode(data[3]);
                String password = decode(data[4]);
                String phone = decode(data[5]);

                User user = null;

                switch (type) {

                    case "Admin":
                        user = new Admin(
                                id, name, email, password, phone
                        );
                        break;

                    case "Employee":
                        user = new Employee(
                                id, name, email, password, phone
                        );
                        break;

                    case "Technician":
                        user = new Technician(
                                id, name, email, password, phone
                        );
                        break;

                    case "Supervisor":
                        user = new Supervisor(
                                id, name, email, password, phone
                        );
                        break;
                }

                if (user != null && searchUser(id) == null) {
                    users.add(user);
                }

            } catch (Exception e) {
                System.out.println(
                        "Could not load a user record: " + e.getMessage()
                );
            }
        }

        System.out.println("Users loaded: " + users.size());
    }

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
        saveUsers();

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
            saveUsers();

            System.out.println("User removed successfully!");
            return true;
        }

        System.out.println("Invalid user!");
        return false;
    }

    // Update User (Admin)
    public boolean updateUser(
            int userId,
            String newName,
            String newEmail,
            String newPhone
    ) {

        User user = searchUser(userId);

        if (user == null) {
            System.out.println("Invalid user!");
            return false;
        }

        user.setName(newName);
        user.setEmail(newEmail);
        user.setPhone(newPhone);

        // Save updated data in users.txt
        saveUsers();

        System.out.println("User updated and saved successfully!");
        return true;
    }

    // Update My Profile
    public boolean updateMyProfile(
            AuthenticationManager authManager,
            String newName,
            String newEmail,
            String newPhone
    ) {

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

        // Save updated profile in users.txt
        saveUsers();

        System.out.println("Profile updated and saved successfully!");
        return true;
    }

    // Get All Users
    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
