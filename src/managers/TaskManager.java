package managers;

import java.util.ArrayList; //a data structure stores Objects not Primitive Data Type

import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;
import models.MaintenanceRequest;
import models.User;
import models.Technician;
import models.Supervisor;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import utils.FileManager;

public class TaskManager {

    private ArrayList<TaskAssignment> assignments; //a list to store all assignments 
    private ArrayList<WorkLog> workLogs;

    private int nextAssignmentID; //the next ID we use for the next assignment
    private int nextWorkLogID;
    private RequestManager requestManager;
    private UserManager userManager;
    private AuthenticationManager authenticationManager;
    private AuthorizationManager authorizationManager;
    private static final String TASKS_FILE = "data/tasks.txt";
    private static final String WORK_LOGS_FILE = "data/work_logs.txt";


    public TaskManager() { //no arg constructor

        assignments = new ArrayList<>();
        workLogs = new ArrayList<>();

        nextAssignmentID = 1;
        nextWorkLogID = 1;
        
        loadData();
    }

    public TaskManager(RequestManager requestManager) {

        this();

        this.requestManager = requestManager;
    }

    public TaskManager(
            RequestManager requestManager,
            UserManager userManager,
            AuthenticationManager authenticationManager,
            AuthorizationManager authorizationManager) {

        this();

        this.requestManager = requestManager;
        this.userManager = userManager;
        this.authenticationManager = authenticationManager;
        this.authorizationManager = authorizationManager;
    }

    private void loadData() {

    // Load Task Assignments
        List<String> taskLines = FileManager.loadList(TASKS_FILE);

        for (String line : taskLines) {

            try {
                String[] data = line.split("\\|", -1);

                if (data.length != 6) {
                    continue;
                }

                int assignmentID = Integer.parseInt(data[0]);
                String requestID = data[1];
                int technicianID = Integer.parseInt(data[2]);
                int supervisorID = Integer.parseInt(data[3]);
                LocalDate assignmentDate = LocalDate.parse(data[4]);
                TaskPhase phase = TaskPhase.valueOf(data[5]);

                TaskAssignment task = new TaskAssignment(
                    assignmentID,
                    requestID,
                    technicianID,
                    supervisorID,
                    assignmentDate,
                    phase
                );

                assignments.add(task);

                if (assignmentID >= nextAssignmentID) {
                    nextAssignmentID = assignmentID + 1;
                }

            } catch (RuntimeException e) {
                System.out.println("Invalid task data: " + line);
            }
        }

          // Load Work Logs
        List<String> logLines = FileManager.loadList(WORK_LOGS_FILE);

        for (String line : logLines) {

            try {
                String[] data = line.split("\\|", -1);

                if (data.length != 6) {
                    continue;
                }

                int workLogID = Integer.parseInt(data[0]);
                int assignmentID = Integer.parseInt(data[1]);
                int technicianID = Integer.parseInt(data[2]);
                double timeSpent = Double.parseDouble(data[3]);

                String description = new String(
                    Base64.getDecoder().decode(data[4]),
                    StandardCharsets.UTF_8
                );

                LocalDate workDate = LocalDate.parse(data[5]);

                WorkLog log = new WorkLog(
                    workLogID,
                    assignmentID,
                    technicianID,
                    timeSpent,
                    description,
                    workDate
                );

                workLogs.add(log);

                if (workLogID >= nextWorkLogID) {
                    nextWorkLogID = workLogID + 1;
                }

            } catch (RuntimeException e) {
                System.out.println("Invalid work log data: " + line);
            }
        }
    }

    private void saveAssignments() {

        ArrayList<String> lines = new ArrayList<>();

        for (TaskAssignment task : assignments) {

            lines.add(
                task.getAssignmentID() + "|" +
                task.getRequestID() + "|" +
                task.getTechnicianID() + "|" +
                task.getSupervisorID() + "|" +
                task.getAssignmentDate() + "|" +
                task.getTaskPhase()
            );
        }

        FileManager.saveList(TASKS_FILE, lines);
    }

    private void saveWorkLogs() {

        ArrayList<String> lines = new ArrayList<>();

        for (WorkLog log : workLogs) {

            String encodedDescription = Base64.getEncoder()
                .encodeToString(
                    log.getDescription().getBytes(StandardCharsets.UTF_8)
                );

            lines.add(
                log.getWorkLogID() + "|" +
                log.getAssignmentID() + "|" +
                log.getTechnicianID() + "|" +
                log.getTimeSpent() + "|" +
                encodedDescription + "|" +
                log.getWorkDate()
            );
        }

        FileManager.saveList(WORK_LOGS_FILE, lines);
    }

// 1. Assign a request to a technician

    public TaskAssignment assignTask(
            String requestID,
            int technicianID,
            int supervisorID) {

        if (requestID == null || requestID.isBlank() ||
                technicianID <= 0 || supervisorID <= 0) {

            throw new IllegalArgumentException(
                "Invalid IDs."
            );
        }

        for (TaskAssignment task : assignments) {

            if (task.getRequestID().equals(requestID) &&
                    task.getTaskPhase() != TaskPhase.COMPLETED &&
                    task.getTaskPhase() != TaskPhase.CANCELED) {

                throw new IllegalStateException(
                    "This request already has an active assignment."
                );
            }
        }

        validateSupervisor(supervisorID);

        validateTechnician(technicianID);

        if (requestManager == null) {
            throw new IllegalStateException(
                "RequestManager is not initialized."
            );
        }

        MaintenanceRequest request =
                requestManager.getRequest(requestID);

        if (!request.getStatus().equals(MaintenanceRequest.PENDING)) {
            throw new IllegalStateException(
                "Only pending requests can be assigned."
            );
        }

        requestManager.updateStatus(
            requestID,
            MaintenanceRequest.ASSIGNED
        );

        TaskAssignment newTask = new TaskAssignment(
            nextAssignmentID,
            requestID,
            technicianID,
            supervisorID
        );

        assignments.add(newTask); //add the new assignment to the arraylist
        nextAssignmentID++; //update the assignment ID
        saveAssignments();

        return newTask;
    }

    public void cancelAssignmentForRequest(String requestID) {

        if (requestID == null || requestID.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid request ID."
            );
        }

        for (TaskAssignment task : assignments) {

            if (task.getRequestID().equals(requestID)
                    && task.getTaskPhase() == TaskPhase.ASSIGNED) {

                task.setTaskPhase(TaskPhase.CANCELED);
                saveAssignments();
                return;
            }
        }
    }

// 2. Reassign a task to another technician

    public void reassignTask(
            int assignmentID,
            int newTechnicianID,
            int supervisorID) {

        if (newTechnicianID <= 0 || supervisorID <= 0) {
            throw new IllegalArgumentException(
                "IDs must be positive."
            );
        }

        validateSupervisor(supervisorID);
        validateTechnician(newTechnicianID);

        TaskAssignment task = getTaskByID(assignmentID);

        if (task == null) {
            throw new IllegalArgumentException(
                "Assignment not found."
            );
        }

        if (task.getTaskPhase() == TaskPhase.COMPLETED ||
                task.getTaskPhase() == TaskPhase.CANCELED) {

            throw new IllegalStateException(
                "Cannot reassign a finished or canceled task."
            );
        }

        task.setTechnicianID(newTechnicianID);
        task.setSupervisorID(supervisorID);
        saveAssignments();
    }

// 3. Update task status

    public void updateTaskStatus(
            int assignmentID,
            TaskPhase newStatus) {

        TaskAssignment task = getTaskByID(assignmentID);

        if (task == null) {
            throw new IllegalArgumentException(
                "Assignment not found."
            );
        }
        validateAssignedTechnician(task);
        if (newStatus == null) {
            throw new IllegalArgumentException(
                "Status cannot be null."
            );
        }

        TaskPhase currentStatus = task.getTaskPhase();

        boolean validTransition =
            (currentStatus == TaskPhase.ASSIGNED &&
                    (newStatus == TaskPhase.IN_PROGRESS ||
                     newStatus == TaskPhase.CANCELED))

            || (currentStatus == TaskPhase.IN_PROGRESS &&
                    (newStatus == TaskPhase.COMPLETED ||
                     newStatus == TaskPhase.CANCELED));

        if (!validTransition) {
            throw new IllegalStateException(
                "Invalid task status transition."
            );
        }

       if (requestManager == null) {
            throw new IllegalStateException(
                "RequestManager is not initialized."
            );
        }

// Make sure the request exists before changing anything
        requestManager.getRequest(task.getRequestID());

// Update the request status first
        requestManager.updateStatus(
            task.getRequestID(),
            getRequestStatus(newStatus)
        );

// Update the task status after successful request update
        task.setTaskPhase(newStatus);
        saveAssignments();
    }

// 4. Search for a task by its ID

    public TaskAssignment getTaskByID(int assignmentID) {

        if (assignmentID <= 0) {
            throw new IllegalArgumentException(
                "Assignment ID must be positive."
            );
        }

        for (TaskAssignment task : assignments) {

            if (task.getAssignmentID() == assignmentID) {
                return task;
            }
        }

        return null;
    }

// 5. Get all tasks assigned to a technician

    public ArrayList<TaskAssignment> getTasksForTechnician(
            int technicianID) {
        
        if (technicianID <= 0) {
            throw new IllegalArgumentException(
                "Technician ID must be positive."
            );
        }

        ArrayList<TaskAssignment> result = new ArrayList<>();

        for (TaskAssignment task : assignments) {

            if (task.getTechnicianID() == technicianID) {
                result.add(task);
            }
        }

        return result;
    }


    public ArrayList<TaskAssignment> getTasksByStatus( //to show all tasks with the same status
            TaskPhase status) {

        if (status == null) {
            throw new IllegalArgumentException(
                "Status cannot be null."
            );
        }

        ArrayList<TaskAssignment> result = new ArrayList<>();

        for (TaskAssignment task : assignments) {

            if (task.getTaskPhase() == status) {
                result.add(task);
            }
        }

        return result;
    }


// 6. Get all assignments

    public ArrayList<TaskAssignment> getAllAssignments() {

        return new ArrayList<>(assignments);
    }

// 7. Add a work log

    public WorkLog addWorkLog(
            int assignmentID,
            int technicianID,
            double timeSpent,
            String description) {

        TaskAssignment task = getTaskByID(assignmentID);

        if (task == null) {
            throw new IllegalArgumentException(
                "Assignment not found."
            );
        }
        validateAssignedTechnician(task);
        if (task.getTechnicianID() != technicianID) {
            throw new IllegalArgumentException(
                "This technician is not assigned to this task."
            );
        }

        if (task.getTaskPhase() != TaskPhase.IN_PROGRESS) {
            throw new IllegalStateException(
                "Work logs can only be added to tasks in progress."
            );
        }

        WorkLog log = new WorkLog(
            nextWorkLogID,
            assignmentID,
            technicianID,
            timeSpent,
            description
        );

        workLogs.add(log);
        nextWorkLogID++;
        saveWorkLogs();
        return log;
    }

// 8. Get work logs for a specific task

    public ArrayList<WorkLog> getWorkLogsForTask(int assignmentID) {

        if (getTaskByID(assignmentID) == null) {
            throw new IllegalArgumentException("Assignment not found.");
        }

        ArrayList<WorkLog> result = new ArrayList<>();

        for (WorkLog log : workLogs) {

            if (log.getAssignmentID() == assignmentID) {
                result.add(log);
            }
        }

        return result;
    }

// 9. Get all work logs

    public ArrayList<WorkLog> getAllWorkLogs() {

        return new ArrayList<>(workLogs);
    }


    public double getTotalTimeSpent(int assignmentID) {

        if (getTaskByID(assignmentID) == null) {
            throw new IllegalArgumentException(
                "Assignment not found."
            );
        }

        double totalTime = 0;

        for (WorkLog log : workLogs) {

            if (log.getAssignmentID() == assignmentID) {
                totalTime += log.getTimeSpent();
            }
        }

        return totalTime;
    }


    public ArrayList<WorkLog> getWorkLogsForTechnician(
            int technicianID) {

        if (technicianID <= 0) {
            throw new IllegalArgumentException(
                "Technician ID must be positive."
            );
        }

        ArrayList<WorkLog> result = new ArrayList<>();

        for (WorkLog log : workLogs) {

            if (log.getTechnicianID() == technicianID) {
                result.add(log);
            }
        }

        return result;
    }

    private User getLoggedInUser() {

        if (authenticationManager == null) {
            throw new IllegalStateException(
                "AuthenticationManager is not initialized."
            );
        }

        User user = authenticationManager.getLoggedInUser();

        if (user == null) {
            throw new IllegalStateException(
                "Please login first."
            );
        }

        return user;
    }

    private void validateSupervisor(int supervisorID) {

        if (authorizationManager == null) {
            throw new IllegalStateException(
                "AuthorizationManager is not initialized."
            );
        }

        User user = getLoggedInUser();

        if (!authorizationManager.canAssignTasks(user)
                || !(user instanceof Supervisor)
                || user.getUserId() != supervisorID) {

            throw new IllegalStateException(
                "Only the logged-in supervisor can assign tasks."
            );
        }
    }

    private void validateTechnician(int technicianID) {

        if (userManager == null) {
            throw new IllegalStateException(
                "UserManager is not initialized."
            );
        }

        User technician = userManager.searchUser(technicianID);

        if (!(technician instanceof Technician)) {

            throw new IllegalArgumentException(
                "Invalid technician ID."
            );
        }
    }

    private void validateAssignedTechnician(TaskAssignment task) {

        if (authorizationManager == null) {
            throw new IllegalStateException(
                "AuthorizationManager is not initialized."
            );
        }

        User user = getLoggedInUser();

        if (!authorizationManager.canUpdateTaskStatus(user)
                || !(user instanceof Technician)
                || user.getUserId() != task.getTechnicianID()) {

            throw new IllegalStateException(
                "You are not authorized to update this task."
            );
        }
    }

    private String getRequestStatus(TaskPhase phase) {

        if (phase == TaskPhase.ASSIGNED) {
            return MaintenanceRequest.ASSIGNED;
        }

        if (phase == TaskPhase.IN_PROGRESS) {
            return MaintenanceRequest.IN_PROGRESS;
        }

        if (phase == TaskPhase.COMPLETED) {
            return MaintenanceRequest.COMPLETED;
        }

        if (phase == TaskPhase.CANCELED) {
            return MaintenanceRequest.CANCELED;
        }

        throw new IllegalArgumentException(
            "Invalid task phase."
        );
    }


}

