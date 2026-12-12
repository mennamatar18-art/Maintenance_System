import javax.swing.SwingUtilities;
import gui.*;
import managers.AuthenticationManager;
import managers.AuthorizationManager;
import managers.TaskManager;
import managers.UserManager;
import managers.RequestManager;
import models.Admin;
import models.Employee;
import models.Supervisor;
import models.Technician;
import models.RequestType;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserManager userManager = new UserManager();

            AuthenticationManager authManager =
                    new AuthenticationManager(userManager);

            AuthorizationManager authzManager =
                    new AuthorizationManager();

            RequestManager requestManager =
                    new RequestManager();

            List<RequestType> requestTypes = new ArrayList<>();

            requestTypes.add(new RequestType(1, "Electrical"));
            requestTypes.add(new RequestType(2, "Plumbing"));
            requestTypes.add(new RequestType(3, "Computer Maintenance"));

            TaskManager taskManager = new TaskManager(
                    requestManager,
                    userManager,
                    authManager,
                    authzManager
            );

            userManager.addUser(new Admin(1, "System Admin", "admin@gmail.com", "1234", "01000000000"));
            userManager.addUser(new Employee(2, "Ahmed Employee", "emp@gmail.com", "1234", "01100000000"));
            userManager.addUser(new Supervisor(3, "Sara Supervisor", "sup@gmail.com", "1234", "01200000000"));
            userManager.addUser(new Technician(4, "Omar Tech", "tech@gmail.com", "1234", "01500000000"));

            new LoginFrame(
                userManager,
                authManager,
                authzManager,
                taskManager,
                requestManager,
                requestTypes
            ).setVisible(true);
        });
    }
}
