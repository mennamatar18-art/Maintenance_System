import managers.*;
import models.*;
import enums.TaskPhase;

public class TaskManagerTest {

    private static UserManager userManager;
    private static AuthenticationManager authManager;
    private static AuthorizationManager authorizationManager;
    private static RequestManager requestManager;
    private static TaskManager taskManager;

    private static Supervisor supervisor;
    private static Technician technician1;
    private static Technician technician2;

    private static MaintenanceRequest request1;
    private static MaintenanceRequest request2;
    private static MaintenanceRequest request3;
    private static MaintenanceRequest request4;
    private static MaintenanceRequest request5;

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        setup();

        System.out.println("\n========== TASK MANAGER TESTS ==========\n");

        // =========================================
        // 1. CONSTRUCTORS AND INITIALIZATION
        // =========================================

        test("Full constructor initializes TaskManager", () -> {
            check(taskManager != null, "TaskManager is null");
            check(taskManager.getAllAssignments().isEmpty(),
                    "Assignments list should be empty");
            check(taskManager.getAllWorkLogs().isEmpty(),
                    "WorkLogs list should be empty");
        });

        test("No-argument constructor reports missing dependencies", () -> {
            TaskManager manager = new TaskManager();

            expectThrows(IllegalStateException.class,
                    () -> manager.assignTask("REQ-001", 101, 201));
        });

        test("RequestManager-only constructor reports missing dependencies", () -> {
            TaskManager manager = new TaskManager(requestManager);

            expectThrows(IllegalStateException.class,
                    () -> manager.assignTask("REQ-001", 101, 201));
        });

        // =========================================
        // 2. ASSIGN TASK
        // =========================================

        test("Assign a valid request", () -> {
            TaskAssignment assignment =
                    taskManager.assignTask(request1.getCode(), 101, 201);

            check(assignment != null, "Assignment was not created");
            check(assignment.getAssignmentID() == 1, "Wrong assignment ID");
            check(assignment.getRequestID().equals(request1.getCode()),
                    "Wrong request ID");
            check(assignment.getTechnicianID() == 101,
                    "Wrong technician ID");
            check(assignment.getSupervisorID() == 201,
                    "Wrong supervisor ID");
            check(assignment.getTaskPhase() == TaskPhase.ASSIGNED,
                    "Initial phase should be ASSIGNED");
            check(assignment.getAssignmentDate() != null,
                    "Assignment date is null");
            check(request1.getStatus().equals(MaintenanceRequest.ASSIGNED),
                    "Request status was not updated");
        });

        test("Reject null request ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(null, 101, 201));
        });

        test("Reject empty request ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(" ", 101, 201));
        });

        test("Reject zero technician ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(request2.getCode(), 0, 201));
        });

        test("Reject negative supervisor ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(request2.getCode(), 101, -1));
        });

        test("Reject nonexistent request", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask("REQ-999", 101, 201));
        });

        test("Reject nonexistent technician", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(request2.getCode(), 999, 201));
        });

        test("Reject assigning to a user who is not a Technician", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.assignTask(request2.getCode(), 201, 201));
        });

        test("Reject assignment by a different supervisor ID", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request2.getCode(), 101, 999));
        });

        test("Reject duplicate active assignment", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request1.getCode(), 102, 201));
        });

        test("Reject assignment when request is not Pending", () -> {
            requestManager.updateStatus(
                    request5.getCode(), MaintenanceRequest.COMPLETED);

            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request5.getCode(), 101, 201));
        });

        test("Reject assignment when logged in as Technician", () -> {
            switchUser(101, "tech123");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request2.getCode(), 101, 201));

            switchUser(201, "super123");
        });

        test("Reject assignment when nobody is logged in", () -> {
            authManager.logout();

            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request2.getCode(), 101, 201));

            authManager.login(201, "super123");
        });

        // =========================================
        // 3. SEARCH AND RETRIEVE ASSIGNMENTS
        // =========================================

        test("Get assignment by valid ID", () -> {
            TaskAssignment assignment = taskManager.getTaskByID(1);

            check(assignment != null, "Assignment not found");
            check(assignment.getAssignmentID() == 1,
                    "Returned assignment has wrong ID");
        });

        test("Return null for nonexistent assignment ID", () -> {
            check(taskManager.getTaskByID(999) == null,
                    "Expected null for nonexistent assignment");
        });

        test("Reject zero assignment ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getTaskByID(0));
        });

        test("Reject negative assignment ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getTaskByID(-1));
        });

        test("Get all assignments", () -> {
            check(taskManager.getAllAssignments().size() == 1,
                    "Expected one assignment");
        });

        test("Get assignments by technician", () -> {
            check(taskManager.getTasksForTechnician(101).size() == 1,
                    "Technician 101 should have one assignment");
        });

        test("Reject invalid technician ID in search", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getTasksForTechnician(0));
        });

        test("Get assignments by status", () -> {
            check(taskManager.getTasksByStatus(TaskPhase.ASSIGNED).size() == 1,
                    "Expected one ASSIGNED task");
            check(taskManager.getTasksByStatus(TaskPhase.COMPLETED).isEmpty(),
                    "There should be no completed tasks yet");
        });

        test("Reject null status in search", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getTasksByStatus(null));
        });

        test("getAllAssignments returns a separate list", () -> {
            int originalSize = taskManager.getAllAssignments().size();

            taskManager.getAllAssignments().clear();

            check(taskManager.getAllAssignments().size() == originalSize,
                    "Changing returned list affected original assignments");
        });

        // =========================================
        // 4. REASSIGN TASK
        // =========================================

        test("Reassign task to another technician", () -> {
            taskManager.reassignTask(1, 102, 201);

            TaskAssignment assignment = taskManager.getTaskByID(1);

            check(assignment.getTechnicianID() == 102,
                    "Technician was not changed");
            check(assignment.getSupervisorID() == 201,
                    "Supervisor ID was not updated");
        });

        test("Reject reassignment to nonexistent technician", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.reassignTask(1, 999, 201));
        });

        test("Reject reassignment using invalid technician ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.reassignTask(1, 0, 201));
        });

        test("Reject reassignment using invalid supervisor ID", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.reassignTask(1, 102, 999));
        });

        test("Reject reassignment of nonexistent assignment", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.reassignTask(999, 102, 201));
        });

        test("Reject reassignment by Technician", () -> {
            switchUser(102, "tech456");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.reassignTask(1, 101, 201));

            switchUser(201, "super123");
        });

        // =========================================
        // 5. UPDATE TASK STATUS
        // =========================================

        test("Reject status update by Supervisor", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.updateTaskStatus(1, TaskPhase.IN_PROGRESS));
        });

        test("Reject status update for nonexistent assignment", () -> {
            switchUser(102, "tech456");

            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.updateTaskStatus(999, TaskPhase.IN_PROGRESS));
        });

        test("Reject null new status", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.updateTaskStatus(1, null));
        });

        test("Reject update by the previous technician", () -> {
            switchUser(101, "tech123");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.updateTaskStatus(1, TaskPhase.IN_PROGRESS));

            switchUser(102, "tech456");
        });

        test("Reject invalid transition ASSIGNED to COMPLETED", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.updateTaskStatus(1, TaskPhase.COMPLETED));
        });

        test("Reject invalid transition ASSIGNED to ASSIGNED", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.updateTaskStatus(1, TaskPhase.ASSIGNED));
        });

        test("Update status from ASSIGNED to IN_PROGRESS", () -> {
            taskManager.updateTaskStatus(1, TaskPhase.IN_PROGRESS);

            check(taskManager.getTaskByID(1).getTaskPhase()
                    == TaskPhase.IN_PROGRESS,
                    "Task phase was not updated");

            check(request1.getStatus().equals(MaintenanceRequest.IN_PROGRESS),
                    "Request status was not synchronized");
        });

        test("Reject transition from IN_PROGRESS back to ASSIGNED", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.updateTaskStatus(1, TaskPhase.ASSIGNED));
        });

        // =========================================
        // 6. ADD WORK LOG
        // =========================================

        test("Add a valid work log", () -> {
            WorkLog log = taskManager.addWorkLog(
                    1, 102, 2.5, "Replaced the damaged power supply");

            check(log != null, "WorkLog was not created");
            check(log.getWorkLogID() == 1, "Wrong WorkLog ID");
            check(log.getAssignmentID() == 1, "Wrong assignment ID");
            check(log.getTechnicianID() == 102, "Wrong technician ID");
            check(log.getTimeSpent() == 2.5, "Wrong time spent");
            check(log.getWorkDate() != null, "Work date is null");
        });

        test("Add another valid work log", () -> {
            taskManager.addWorkLog(
                    1, 102, 1.5, "Tested the power supply");

            check(taskManager.getAllWorkLogs().size() == 2,
                    "Expected two work logs");
        });

        test("Reject work log for nonexistent assignment", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            999, 102, 1.0, "Test"));
        });

        test("Reject work log with wrong technician ID", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            1, 101, 1.0, "Test"));
        });

        test("Reject work log with zero time", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            1, 102, 0, "Test"));
        });

        test("Reject work log with negative time", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            1, 102, -2, "Test"));
        });

        test("Reject work log with empty description", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            1, 102, 1.0, " "));
        });

        test("Reject work log with null description", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.addWorkLog(
                            1, 102, 1.0, null));
        });

        test("Reject work log by another technician", () -> {
            switchUser(101, "tech123");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.addWorkLog(
                            1, 101, 1.0, "Test"));

            switchUser(102, "tech456");
        });

        // =========================================
        // 7. WORK LOG SEARCH AND CALCULATIONS
        // =========================================

        test("Get work logs for a task", () -> {
            check(taskManager.getWorkLogsForTask(1).size() == 2,
                    "Expected two work logs for assignment 1");
        });

        test("Get all work logs", () -> {
            check(taskManager.getAllWorkLogs().size() == 2,
                    "Expected two work logs");
        });

        test("Calculate total time spent", () -> {
            check(taskManager.getTotalTimeSpent(1) == 4.0,
                    "Expected total time to be 4.0 hours");
        });

        test("Get work logs for technician", () -> {
            check(taskManager.getWorkLogsForTechnician(102).size() == 2,
                    "Technician 102 should have two work logs");
        });

        test("Reject invalid technician ID in work log search", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getWorkLogsForTechnician(0));
        });

        test("Reject work log search for nonexistent assignment", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getWorkLogsForTask(999));
        });

        test("Reject total time search for nonexistent assignment", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.getTotalTimeSpent(999));
        });

        test("getAllWorkLogs returns a separate list", () -> {
            int originalSize = taskManager.getAllWorkLogs().size();

            taskManager.getAllWorkLogs().clear();

            check(taskManager.getAllWorkLogs().size() == originalSize,
                    "Changing returned list affected original work logs");
        });

        // =========================================
        // 8. COMPLETE TASK
        // =========================================

        test("Update status from IN_PROGRESS to COMPLETED", () -> {
            taskManager.updateTaskStatus(1, TaskPhase.COMPLETED);

            check(taskManager.getTaskByID(1).getTaskPhase()
                    == TaskPhase.COMPLETED,
                    "Task was not completed");

            check(request1.getStatus().equals(MaintenanceRequest.COMPLETED),
                    "Request was not marked completed");
        });

        test("Reject reassignment of completed task", () -> {
            switchUser(201, "super123");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.reassignTask(1, 101, 201));
        });

        test("Reject work log after task completion", () -> {
            switchUser(102, "tech456");

            expectThrows(IllegalStateException.class,
                    () -> taskManager.addWorkLog(
                            1, 102, 1.0, "Extra work"));
        });

        // =========================================
        // 9. CANCEL ASSIGNMENT THROUGH REQUEST MANAGER
        // =========================================

        test("Assign second request", () -> {
            switchUser(201, "super123");

            TaskAssignment assignment =
                    taskManager.assignTask(request2.getCode(), 101, 201);

            check(assignment.getAssignmentID() == 2,
                    "Second assignment should have ID 2");
        });

        test("Cancel assigned request and its assignment", () -> {
            requestManager.cancelRequest(request2.getCode());
            taskManager.cancelAssignmentForRequest(request2.getCode());

            TaskAssignment assignment = taskManager.getTaskByID(2);

            check(request2.getStatus().equals(MaintenanceRequest.CANCELED),
                    "Request was not canceled");

            check(assignment.getTaskPhase() == TaskPhase.CANCELED,
                    "Assignment was not canceled");
        });

        test("Reject reassignment of canceled task", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.reassignTask(2, 102, 201));
        });

        test("Reject assignment again after request cancellation", () -> {
            expectThrows(IllegalStateException.class,
                    () -> taskManager.assignTask(request2.getCode(), 102, 201));
        });

        test("Reject null request ID in cancelAssignmentForRequest", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.cancelAssignmentForRequest(null));
        });

        test("Reject empty request ID in cancelAssignmentForRequest", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> taskManager.cancelAssignmentForRequest(" "));
        });

        // =========================================
        // 10. TECHNICIAN CANCELS AN ASSIGNED TASK
        // =========================================

        test("Assign third request", () -> {
            switchUser(201, "super123");

            TaskAssignment assignment =
                    taskManager.assignTask(request3.getCode(), 101, 201);

            check(assignment.getAssignmentID() == 3,
                    "Third assignment should have ID 3");
        });

        test("Technician cancels an assigned task", () -> {
            switchUser(101, "tech123");

            taskManager.updateTaskStatus(3, TaskPhase.CANCELED);

            check(taskManager.getTaskByID(3).getTaskPhase()
                    == TaskPhase.CANCELED,
                    "Assignment was not canceled");

            check(request3.getStatus().equals(MaintenanceRequest.CANCELED),
                    "Request status was not synchronized");
        });

        // =========================================
        // 11. TECHNICIAN CANCELS AN IN-PROGRESS TASK
        // =========================================

        test("Assign fourth request", () -> {
            switchUser(201, "super123");

            TaskAssignment assignment =
                    taskManager.assignTask(request4.getCode(), 101, 201);

            check(assignment.getAssignmentID() == 4,
                    "Fourth assignment should have ID 4");
        });

        test("Start fourth task", () -> {
            switchUser(101, "tech123");

            taskManager.updateTaskStatus(4, TaskPhase.IN_PROGRESS);

            check(taskManager.getTaskByID(4).getTaskPhase()
                    == TaskPhase.IN_PROGRESS,
                    "Task did not move to IN_PROGRESS");

            check(request4.getStatus().equals(MaintenanceRequest.IN_PROGRESS),
                    "Request status was not synchronized");
        });

        test("Cancel an in-progress task", () -> {
            taskManager.updateTaskStatus(4, TaskPhase.CANCELED);

            check(taskManager.getTaskByID(4).getTaskPhase()
                    == TaskPhase.CANCELED,
                    "Task was not canceled");

            check(request4.getStatus().equals(MaintenanceRequest.CANCELED),
                    "Request was not canceled");
        });

        // =========================================
        // 12. FINAL COUNTS AND STATUS FILTERS
        // =========================================

        test("Final assignment count", () -> {
            check(taskManager.getAllAssignments().size() == 4,
                    "Expected four assignments");
        });

        test("Final work log count", () -> {
            check(taskManager.getAllWorkLogs().size() == 2,
                    "Expected two work logs");
        });

        test("Get completed assignments", () -> {
            check(taskManager.getTasksByStatus(TaskPhase.COMPLETED).size() == 1,
                    "Expected one completed assignment");
        });

        test("Get canceled assignments", () -> {
            check(taskManager.getTasksByStatus(TaskPhase.CANCELED).size() == 3,
                    "Expected three canceled assignments");
        });

        test("Get assignments for technician 101", () -> {
            check(taskManager.getTasksForTechnician(101).size() == 3,
                    "Technician 101 should have three assignments");
        });

        test("Get assignments for technician 102", () -> {
            check(taskManager.getTasksForTechnician(102).size() == 1,
                    "Technician 102 should have one assignment");
        });

        // =========================================
        // 13. FINAL SUMMARY
        // =========================================

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total : " + (passed + failed));

        if (failed == 0) {
            System.out.println("\nALL TESTS PASSED!");
        } else {
            System.out.println("\nSOME TESTS FAILED. Check the messages above.");
        }
    }

    // =============================================
    // SETUP
    // =============================================

    private static void setup() {

        userManager = new UserManager();

        supervisor = new Supervisor(
                201, "Supervisor", "supervisor@test.com",
                "super123", "01000000001");

        technician1 = new Technician(
                101, "Technician One", "tech1@test.com",
                "tech123", "01000000002");

        technician2 = new Technician(
                102, "Technician Two", "tech2@test.com",
                "tech456", "01000000003");

        userManager.addUser(supervisor);
        userManager.addUser(technician1);
        userManager.addUser(technician2);

        authManager = new AuthenticationManager(userManager);
        authorizationManager = new AuthorizationManager();
        requestManager = new RequestManager();

        TaskManager manager = new TaskManager(
                requestManager,
                userManager,
                authManager,
                authorizationManager
        );

        taskManager = manager;

        authManager.login(201, "super123");

        RequestType type = new RequestType(1, "Electrical");

        request1 = requestManager.createRequest(
                "101", "Power problem",
                "Power supply is damaged", "Room 1", type);

        request2 = requestManager.createRequest(
                "101", "Lighting problem",
                "Light is not working", "Room 2", type);

        request3 = requestManager.createRequest(
                "101", "Computer problem",
                "Computer does not start", "Lab 1", type);

        request4 = requestManager.createRequest(
                "101", "Network problem",
                "Network connection is down", "Lab 2", type);

        request5 = requestManager.createRequest(
                "101", "Printer problem",
                "Printer is not working", "Office", type);
    }

    // =============================================
    // TEST HELPER
    // =============================================

    private static void test(String testName, Runnable test) {

        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + testName);
        } catch (Throwable e) {
            failed++;
            System.out.println("[FAIL] " + testName);
            System.out.println("       Reason: " + e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static <T extends Throwable> void expectThrows(
            Class<T> expectedException,
            Runnable action) {

        try {
            action.run();
        } catch (Throwable actualException) {

            if (expectedException.isInstance(actualException)) {
                return;
            }

            throw new AssertionError(
                    "Expected " + expectedException.getSimpleName()
                    + " but got " + actualException.getClass().getSimpleName()
            );
        }

        throw new AssertionError(
                "Expected " + expectedException.getSimpleName()
                + " but no exception was thrown"
        );
    }

    // =============================================
    // LOGIN HELPER
    // =============================================

    private static void switchUser(int userID, String password) {

        if (authManager.getLoggedInUser() != null) {
            authManager.logout();
        }

        boolean loggedIn = authManager.login(userID, password);

        if (!loggedIn) {
            throw new IllegalStateException(
                    "Could not login user with ID: " + userID);
        }
    }
}