/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package managers;

import models.Admin;
import models.Supervisor;
import models.Technician;
import models.User;

/**
 *
 * @author IT
 */

public class AuthorizationManager {

    // Check if user is Admin
    public boolean canManageUsers(User user) {
        return user != null && user instanceof Admin;
    }

    // Check if user is Supervisor
    public boolean canAssignTasks(User user) {
        return user != null && user instanceof Supervisor;
    }

    // Check if user is Technician
    public boolean canUpdateTaskStatus(User user) {
        return user != null && user instanceof Technician;
    }

}
