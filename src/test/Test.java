
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import java.util.List;

import gui.LoginFrame;
import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.UserManager;
import managers.TaskManager;
import managers.RequestManager;

import models.Admin;
import models.Employee;
import models.RequestType;

public class Test {

    public static void main(String[] args) {

        try {
            System.out.println("1 - Starting application");

            UserManager userManager = new UserManager();

            AuthenticationManager authManager =
                    new AuthenticationManager(userManager);

            AuthorizationManager authzManager =
                    new AuthorizationManager();

            RequestManager requestManager = new RequestManager();

            List<RequestType> requestTypes = List.of(
                    new RequestType(1, "Electrical"),
                    new RequestType(2, "Plumbing"),
                    new RequestType(3, "Computer Maintenance")
            );

            System.out.println("2 - Creating TaskManager");

            TaskManager taskManager = new TaskManager(
                    requestManager,
                    userManager,
                    authManager,
                    authzManager
            );

            System.out.println("3 - TaskManager created");

            Admin admin = new Admin(
                    1,
                    "System Admin",
                    "admin@gmail.com",
                    "1234",
                    "01000000000"
            );

            Employee employee = new Employee(
                    2,
                    "Ahmed",
                    "ahmed@gmail.com",
                    "1234",
                    "01100000000"
            );

            Employee employee1 = new Employee(
                    7,
                    "Ahmed hh",
                    "ahmed11@gmail.com",
                    "12345",
                    "01100000000"
            );

            userManager.addUser(admin);
            userManager.addUser(employee);
            userManager.addUser(employee1);

            System.out.println("4 - Opening LoginFrame");

            SwingUtilities.invokeLater(() -> {
                try {
                    LoginFrame login = new LoginFrame(
                            userManager,
                            authManager,
                            authzManager,
                            taskManager,
                            requestManager,
                            requestTypes
                    );

                    login.setVisible(true);

                    System.out.println("5 - LoginFrame opened");

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    null,
                    ex.toString(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
