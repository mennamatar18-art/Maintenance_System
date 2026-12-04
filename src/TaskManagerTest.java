
import managers.TaskManager;
import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;

public class TaskManagerTest {

    public static void main(String[] args) {

        TaskManager manager = new TaskManager();

        // 1. Assign a task

        TaskAssignment task =
            manager.assignTask(101, 5, 2);

        System.out.println("Task assigned successfully!");

        task.displayAssignment();

        // 2. Reassign task to another technician

        manager.reassignTask(1, 7, 2);

        System.out.println("\nNew Technician ID: "
            + manager.getTaskByID(1).getTechnicianID());

        // 3. Start the task

        manager.updateTaskStatus(
            1, TaskPhase.IN_PROGRESS
        );

        System.out.println("\nTask started successfully!");

        // 4. Add a valid work log

        WorkLog log = manager.addWorkLog(
            1,
            7,
            2.5,
            "Replaced the damaged power supply."
        );

        System.out.println("\nWork log added successfully!");

        log.displayWorkLog();

        // 5. Test unauthorized technician

        try {

            manager.addWorkLog(
                1,
                9,
                2.0,
                "Testing unauthorized technician"
            );

            System.out.println("Test Failed!");

        } catch (IllegalArgumentException e) {

            System.out.println(
                "\nTest Passed: " + e.getMessage()
            );
        }

        // 6. Complete the task

        manager.updateTaskStatus(
            1, TaskPhase.COMPLETED
        );

        System.out.println("\nTask completed successfully!");

        // 7. Test invalid status transition

        try {

            manager.updateTaskStatus(
                1, TaskPhase.IN_PROGRESS
            );

            System.out.println("Test Failed!");

        } catch (IllegalStateException e) {

            System.out.println(
                "Test Passed: " + e.getMessage()
            );
        }

        // 8. Display final task information

        System.out.println("\nFinal Task Information:");

        manager.getTaskByID(1).displayAssignment();

        // 9. Display technician tasks

        System.out.println("\nTechnician 7 Tasks:");

        for (TaskAssignment t :
                manager.getTasksForTechnician(7)) {

            t.displayAssignment();
        }

        // 10. Display all work logs

        System.out.println("\nAll Work Logs:");

        for (WorkLog w : manager.getAllWorkLogs()) {

            w.displayWorkLog();
        }

        System.out.println("\nAll tests finished!");

    }
}
