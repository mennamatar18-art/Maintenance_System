package models;

import java.time.LocalDate; //year/month/day -> date of assignment
import enums.TaskPhase;

public class TaskAssignment {
//Encapsulation
    private int assignmentID;
    private String requestID;
    private int technicianID;
    private int supervisorID;
    private LocalDate assignmentDate;
    private TaskPhase taskPhase;

//Constructor
    public TaskAssignment(int assignmentID, String requestID,
                          int technicianID, int supervisorID) {

        this.assignmentID = assignmentID;
        this.requestID = requestID;
        this.technicianID = technicianID;
        this.supervisorID = supervisorID;
        this.assignmentDate = LocalDate.now(); //date of current day
        this.taskPhase = TaskPhase.ASSIGNED;
    }

    public TaskAssignment(
            int assignmentID,
            String requestID,
            int technicianID,
            int supervisorID,
            LocalDate assignmentDate,
            TaskPhase taskPhase) {

        this.assignmentID = assignmentID;
        this.requestID = requestID;
        this.technicianID = technicianID;
        this.supervisorID = supervisorID;
        this.assignmentDate = assignmentDate;
        this.taskPhase = taskPhase;
    }

//getters to read not to edit
    public int getAssignmentID() {
        return assignmentID;
    }

    public String getRequestID() {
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

//setters for specific attributes, that can be changed or edited
    public void setTechnicianID(int technicianID) {
        this.technicianID = technicianID;
    }

    public void setTaskPhase(TaskPhase taskPhase) { //technicians can update the statuses of their assigned tasks
        this.taskPhase = taskPhase;
    }

    public void setSupervisorID(int supervisorID) {
    this.supervisorID = supervisorID;
    }


    public void displayAssignment() { //method to display all info about the assignment through console

        System.out.println("Assignment ID: " + assignmentID);
        System.out.println("Request ID: " + requestID);
        System.out.println("Technician ID: " + technicianID);
        System.out.println("Supervisor ID: " + supervisorID);
        System.out.println("Assignment Date: " + assignmentDate);
        System.out.println("Task Phase: " + taskPhase);
    }
}
