
import managers.TaskManager;
import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;

import java.time.LocalDate;

public class TaskManagerTest {

    private static int passedTests = 0;
    private static int failedTests = 0;

    // =========================================
    // 1. Helper Method: Check a condition
    // =========================================

    public static void check(boolean condition, String testName) {

        if (condition) {
            System.out.println("[PASS] " + testName);
            passedTests++;
        } else {
            System.out.println("[FAIL] " + testName);
            failedTests++;
        }
    }

    // =========================================
    // 2. Helper Method: Compare two values
    // =========================================

    public static void checkEquals(
            Object expected,
            Object actual,
            String testName) {

        check(
            expected == null
                ? actual == null
                : expected.equals(actual),
            testName
        );
    }

    // =========================================
    // 3. Helper Method: Compare double values
    // =========================================

    public static void checkDouble(
            double expected,
            double actual,
            String testName) {

        check(
            Math.abs(expected - actual) < 0.000001,
            testName
        );
    }

    // =========================================
    // 4. Helper Method: Test expected Exceptions
    // =========================================

    public static void expectThrows(
            Class<? extends Throwable> expectedException,
            Runnable action,
            String testName) {

        try {

            action.run();

            check(false, testName);

        } catch (Throwable exception) {

            check(
                expectedException.isInstance(exception),
                testName
            );
        }
    }

    // =========================================
    // MAIN TEST
    // =========================================

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("      TASK MANAGER TESTING");
        System.out.println("======================================");

        TaskManager manager = new TaskManager();

        // -------------------------------------
        // TEST 1: ASSIGN TASK
        // -------------------------------------

        System.out.println("\n--- 1. ASSIGN TASK ---");

        TaskAssignment task1 =
            manager.assignTask(101, 5, 2);

        TaskAssignment task2 =
            manager.assignTask(102, 7, 2);

        TaskAssignment task3 =
            manager.assignTask(103, 5, 3);

        checkEquals(1, task1.getAssignmentID(),
                "First assignment ID should be 1");

        checkEquals(2, task2.getAssignmentID(),
                "Second assignment ID should be 2");

        checkEquals(3, task3.getAssignmentID(),
                "Third assignment ID should be 3");

        checkEquals(101, task1.getRequestID(),
                "Request ID should be correct");

        checkEquals(5, task1.getTechnicianID(),
                "Technician ID should be correct");

        checkEquals(2, task1.getSupervisorID(),
                "Supervisor ID should be correct");

        checkEquals(TaskPhase.ASSIGNED, task1.getTaskPhase(),
                "New task should start as ASSIGNED");

        checkEquals(LocalDate.now(), task1.getAssignmentDate(),
                "Assignment date should be today's date");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.assignTask(0, 5, 2),
            "Reject invalid request ID"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.assignTask(104, -1, 2),
            "Reject invalid technician ID"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.assignTask(104, 5, 0),
            "Reject invalid supervisor ID"
        );

        expectThrows(
            IllegalStateException.class,
            () -> manager.assignTask(101, 7, 2),
            "Reject duplicate active assignment"
        );

        // -------------------------------------
        // TEST 2: SEARCH TASK BY ID
        // -------------------------------------

        System.out.println("\n--- 2. SEARCH TASK ---");

        checkEquals(task1, manager.getTaskByID(1),
                "Find existing task");

        checkEquals(null, manager.getTaskByID(999),
                "Return null for missing task");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getTaskByID(0),
            "Reject invalid assignment ID"
        );

        // -------------------------------------
        // TEST 3: GET TASKS FOR TECHNICIAN
        // -------------------------------------

        System.out.println("\n--- 3. TASKS FOR TECHNICIAN ---");

        checkEquals(2,
                manager.getTasksForTechnician(5).size(),
                "Technician 5 should have two tasks initially");

        checkEquals(1,
                manager.getTasksForTechnician(7).size(),
                "Technician 7 should have one task");

        checkEquals(0,
                manager.getTasksForTechnician(99).size(),
                "Technician without tasks should return empty list");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getTasksForTechnician(0),
            "Reject invalid technician ID"
        );

        // -------------------------------------
        // TEST 4: GET TASKS BY STATUS
        // -------------------------------------

        System.out.println("\n--- 4. TASKS BY STATUS ---");

        checkEquals(3,
                manager.getTasksByStatus(TaskPhase.ASSIGNED).size(),
                "All three tasks should be ASSIGNED");

        checkEquals(0,
                manager.getTasksByStatus(TaskPhase.COMPLETED).size(),
                "No tasks should be completed initially");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getTasksByStatus(null),
            "Reject null status"
        );

        // -------------------------------------
        // TEST 5: GET ALL ASSIGNMENTS
        // -------------------------------------

        System.out.println("\n--- 5. ALL ASSIGNMENTS ---");

        checkEquals(3,
                manager.getAllAssignments().size(),
                "Get all three assignments");

        manager.getAllAssignments().clear();

        checkEquals(3,
                manager.getAllAssignments().size(),
                "Returned list must not modify original list");

        // -------------------------------------
        // TEST 6: REASSIGN TASK
        // -------------------------------------

        System.out.println("\n--- 6. REASSIGN TASK ---");

        manager.reassignTask(1, 6, 3);

        checkEquals(6, task1.getTechnicianID(),
                "Technician should be updated");

        checkEquals(3, task1.getSupervisorID(),
                "Supervisor should be updated");

        checkEquals(101, task1.getRequestID(),
                "Request ID should remain unchanged");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.reassignTask(999, 6, 3),
            "Reject reassignment of missing task"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.reassignTask(1, 0, 3),
            "Reject invalid new technician ID"
        );

        // -------------------------------------
        // TEST 7: UPDATE TASK STATUS
        // -------------------------------------

        System.out.println("\n--- 7. UPDATE TASK STATUS ---");

        expectThrows(
            IllegalStateException.class,
            () -> manager.updateTaskStatus(1, TaskPhase.COMPLETED),
            "Reject ASSIGNED to COMPLETED"
        );

        manager.updateTaskStatus(1, TaskPhase.IN_PROGRESS);

        checkEquals(TaskPhase.IN_PROGRESS,
                task1.getTaskPhase(),
                "ASSIGNED to IN_PROGRESS should work");

        expectThrows(
            IllegalStateException.class,
            () -> manager.updateTaskStatus(1, TaskPhase.IN_PROGRESS),
            "Reject transition to same status"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.updateTaskStatus(1, null),
            "Reject null status"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.updateTaskStatus(999, TaskPhase.IN_PROGRESS),
            "Reject status update for missing task"
        );

        // -------------------------------------
        // TEST 8: ADD WORK LOG
        // -------------------------------------

        System.out.println("\n--- 8. ADD WORK LOG ---");

        expectThrows(
            IllegalStateException.class,
            () -> manager.addWorkLog(
                2, 7, 2.0, "Repair"
            ),
            "Reject work log for ASSIGNED task"
        );

        WorkLog log1 = manager.addWorkLog(
            1,
            6,
            2.5,
            "Replaced damaged motor"
        );

        WorkLog log2 = manager.addWorkLog(
            1,
            6,
            1.0,
            "Tested the machine"
        );

        checkEquals(1, log1.getWorkLogID(),
                "First work log ID should be 1");

        checkEquals(2, log2.getWorkLogID(),
                "Second work log ID should be 2");

        checkEquals(1, log1.getAssignmentID(),
                "Work log should have correct assignment ID");

        checkEquals(6, log1.getTechnicianID(),
                "Work log should have correct technician ID");

        checkDouble(2.5, log1.getTimeSpent(),
                "Work log should store correct time");

        checkEquals("Replaced damaged motor",
                log1.getDescription(),
                "Work log should store correct description");

        checkEquals(LocalDate.now(), log1.getWorkDate(),
                "Work log date should be today's date");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.addWorkLog(
                1, 5, 2.0, "Wrong technician"
            ),
            "Reject work log from unassigned technician"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.addWorkLog(
                999, 6, 2.0, "Missing task"
            ),
            "Reject work log for missing assignment"
        );

        // -------------------------------------
        // TEST 9: WORK LOG CONSTRUCTOR VALIDATION
        // -------------------------------------

        System.out.println("\n--- 9. WORK LOG VALIDATION ---");

        expectThrows(
            IllegalArgumentException.class,
            () -> new WorkLog(10, 1, 6, 0, "Repair"),
            "Reject zero time"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> new WorkLog(10, 1, 6, -2, "Repair"),
            "Reject negative time"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> new WorkLog(10, 1, 6, 2, ""),
            "Reject empty description"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> new WorkLog(10, 1, 6, 2, "   "),
            "Reject blank description"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> new WorkLog(10, 1, 6, 2, null),
            "Reject null description"
        );

        // -------------------------------------
        // TEST 10: GET WORK LOGS FOR TASK
        // -------------------------------------

        System.out.println("\n--- 10. WORK LOGS FOR TASK ---");

        checkEquals(2,
                manager.getWorkLogsForTask(1).size(),
                "Task 1 should have two work logs");

        checkEquals(0,
                manager.getWorkLogsForTask(2).size(),
                "Task 2 should have no work logs");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getWorkLogsForTask(999),
            "Reject work logs search for missing task"
        );

        // -------------------------------------
        // TEST 11: GET ALL WORK LOGS
        // -------------------------------------

        System.out.println("\n--- 11. ALL WORK LOGS ---");

        checkEquals(2,
                manager.getAllWorkLogs().size(),
                "Get all work logs");

        manager.getAllWorkLogs().clear();

        checkEquals(2,
                manager.getAllWorkLogs().size(),
                "Returned work log list must not modify original");

        // -------------------------------------
        // TEST 12: TOTAL TIME SPENT
        // -------------------------------------

        System.out.println("\n--- 12. TOTAL TIME SPENT ---");

        checkDouble(
            3.5,
            manager.getTotalTimeSpent(1),
            "Total time should equal 3.5 hours"
        );

        checkDouble(
            0.0,
            manager.getTotalTimeSpent(2),
            "Task without logs should have zero hours"
        );

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getTotalTimeSpent(999),
            "Reject total time for missing task"
        );

        // -------------------------------------
        // TEST 13: WORK LOGS FOR TECHNICIAN
        // -------------------------------------

        System.out.println("\n--- 13. WORK LOGS FOR TECHNICIAN ---");

        checkEquals(2,
                manager.getWorkLogsForTechnician(6).size(),
                "Technician 6 should have two work logs");

        checkEquals(0,
                manager.getWorkLogsForTechnician(5).size(),
                "Technician 5 should have no work logs");

        expectThrows(
            IllegalArgumentException.class,
            () -> manager.getWorkLogsForTechnician(0),
            "Reject invalid technician ID"
        );

        // -------------------------------------
        // TEST 14: COMPLETE TASK
        // -------------------------------------

        System.out.println("\n--- 14. COMPLETE TASK ---");

        manager.updateTaskStatus(1, TaskPhase.COMPLETED);

        checkEquals(TaskPhase.COMPLETED,
                task1.getTaskPhase(),
                "IN_PROGRESS to COMPLETED should work");

        expectThrows(
            IllegalStateException.class,
            () -> manager.addWorkLog(
                1, 6, 1.0, "Extra work"
            ),
            "Reject work log for completed task"
        );

        expectThrows(
            IllegalStateException.class,
            () -> manager.reassignTask(1, 8, 2),
            "Reject reassignment of completed task"
        );

        // -------------------------------------
        // TEST 15: CANCEL TASK
        // -------------------------------------

        System.out.println("\n--- 15. CANCEL TASK ---");

        manager.updateTaskStatus(2, TaskPhase.CANCELED);

        checkEquals(TaskPhase.CANCELED,
                task2.getTaskPhase(),
                "ASSIGNED to CANCELED should work");

        expectThrows(
            IllegalStateException.class,
            () -> manager.reassignTask(2, 8, 2),
            "Reject reassignment of canceled task"
        );

        // -------------------------------------
        // TEST 16: NEW ASSIGNMENT AFTER COMPLETION
        // -------------------------------------

        System.out.println("\n--- 16. NEW ASSIGNMENT ---");

        TaskAssignment task4 =
            manager.assignTask(101, 8, 2);

        checkEquals(4, task4.getAssignmentID(),
                "New assignment should receive next ID");

        checkEquals(TaskPhase.ASSIGNED, task4.getTaskPhase(),
                "New assignment should start as ASSIGNED");

        // -------------------------------------
        // TEST 17: DISPLAY METHODS
        // -------------------------------------

        System.out.println("\n--- 17. DISPLAY METHODS ---");

        System.out.println("\nDisplaying Assignment:");

        task1.displayAssignment();

        System.out.println("\nDisplaying Work Log:");

        log1.displayWorkLog();

        check(true, "Display methods executed successfully");

        // -------------------------------------
        // FINAL RESULTS
        // -------------------------------------

        System.out.println("\n======================================");
        System.out.println("           TEST RESULTS");
        System.out.println("======================================");

        System.out.println("Passed Tests: " + passedTests);
        System.out.println("Failed Tests: " + failedTests);

        System.out.println("--------------------------------------");

        if (failedTests == 0) {
            System.out.println("ALL TESTS PASSED!");
        } else {
            System.out.println("SOME TESTS FAILED!");
        }

        System.out.println("======================================");
    }
}
