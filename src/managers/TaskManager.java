package managers;

import java.util.ArrayList; //a data structure stores Objects not Primitive Data Type

import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;

public class TaskManager {

    private ArrayList<TaskAssignment> assignments; //a list to store all assignments 
    private ArrayList<WorkLog> workLogs;

    private int nextAssignmentID; //the next ID we use for the next assignment
    private int nextWorkLogID;


    public TaskManager() { //no arg constructor

        assignments = new ArrayList<>();
        workLogs = new ArrayList<>();

        nextAssignmentID = 1;
        nextWorkLogID = 1;
    }

// 1. Assign a request to a technician

    public TaskAssignment assignTask(
            int requestID,
            int technicianID,
            int supervisorID) {

        if (requestID <= 0 || technicianID <= 0 ||
                supervisorID <= 0) {
            throw new IllegalArgumentException(
                "IDs must be positive."
            );
        }

        for (TaskAssignment task : assignments) {

            if (task.getRequestID() == requestID &&
                    task.getTaskPhase() != TaskPhase.COMPLETED &&
                    task.getTaskPhase() != TaskPhase.CANCELED) {

                throw new IllegalStateException(
                    "This request already has an active assignment."
                );
            }
        }

        TaskAssignment newTask = new TaskAssignment(
            nextAssignmentID,
            requestID,
            technicianID,
            supervisorID
        );

        assignments.add(newTask); //add the new assignment to the arraylist
        nextAssignmentID++; //update the assignment ID

        return newTask;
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

        task.setTaskPhase(newStatus);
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


}

