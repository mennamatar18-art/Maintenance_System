
package models;

import java.time.LocalDate;
import enums.TaskPhase;

public class TaskAssignment {

    private int assignmentID;
    private int requestID;
    private int technicianID;
    private int supervisorID;
    private LocalDate assignmentDate;
    private TaskPhase taskPhase;

    public TaskAssignment(int assignmentID, int requestID,
                          int technicianID, int supervisorID) {

        this.assignmentID = assignmentID;
        this.requestID = requestID;
        this.technicianID = technicianID;
        this.supervisorID = supervisorID;
        this.assignmentDate = LocalDate.now();
        this.taskPhase = TaskPhase.ASSIGNED;
    }

    // Getters

    public int getAssignmentID() {
        return assignmentID;
    }

    public int getRequestID() {
        return requestID;
    }

    public int getTechnicianID() {
        return technicianID;
    }

    public int getSupervisorID() {
        return supervisorID;
    }

    public LocalDate getAssignmentDate() {
        return assignmentDate;
    }

    public TaskPhase getTaskPhase() {
        return taskPhase;
    }

    // Setters

    public void setTechnicianID(int technicianID) {
        this.technicianID = technicianID;
    }

    public void setTaskPhase(TaskPhase taskPhase) {
        this.taskPhase = taskPhase;
    }

    public void setSupervisorID(int supervisorID) {
    this.supervisorID = supervisorID;
    }

    // Display assignment information

    public void displayAssignment() {

        System.out.println("Assignment ID: " + assignmentID);
        System.out.println("Request ID: " + requestID);
        System.out.println("Technician ID: " + technicianID);
        System.out.println("Supervisor ID: " + supervisorID);
        System.out.println("Assignment Date: " + assignmentDate);
        System.out.println("Task Phase: " + taskPhase);
    }
}
