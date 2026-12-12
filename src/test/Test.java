/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author IT
 */
//  import models.user;
// import  managers.UserManager;

import javax.swing.SwingUtilities;

import gui.LoginFrame;
import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;
import models.Admin;
import models.Employee;

public class Test {

        public static void main(String[] args) {

                UserManager userManager = new UserManager();

                AuthenticationManager authManager = new AuthenticationManager(userManager);

                AuthorizationManager authzManager = new AuthorizationManager();
                TaskManager taskManager = new TaskManager();
                // Create a sample Admin account
                Admin admin = new Admin(
                                1,
                                "System Admin",
                                "admin@gmail.com",
                                "1234",
                                "01000000000");

                userManager.addUser(admin);

                // Create a sample Employee account
                Employee employee = new Employee(
                                2,
                                "Ahmed",
                                "ahmed@gmail.com",
                                "1234",
                                "01100000000");

                Employee employee1 = new Employee(
                                7,
                                "Ahmed hh",
                                "ahmed11@gmail.com",
                                "12345",
                                "01100000000");

                userManager.addUser(employee);
                userManager.addUser(employee1);

                // Open Login Screen
                SwingUtilities.invokeLater(() -> {

                        new LoginFrame(
                                        userManager,
                                        authManager,
                                        authzManager,
                                        taskManager).setVisible(true);

                });
        }
}
