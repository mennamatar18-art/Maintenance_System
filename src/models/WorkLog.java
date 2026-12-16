package models;

import java.time.LocalDate;

public class WorkLog {

    private int workLogID;
    private int assignmentID;
    private int technicianID;
    private double timeSpent;
    private String description;
    private LocalDate workDate;

    public WorkLog(int workLogID, int assignmentID,
                   int technicianID, double timeSpent,
                   String description) {

        if (timeSpent <= 0) { //Validation
            throw new IllegalArgumentException //the user enterd wrong argu -> the method stops
            ("Time spent must be greater than zero.");
        }

        if (description == null || description.isBlank()) { //discription is mandatory
            throw new IllegalArgumentException(
                "Work description cannot be empty."
            );
        }

        this.workLogID = workLogID;
        this.assignmentID = assignmentID;
        this.technicianID = technicianID;
        this.timeSpent = timeSpent;
        this.description = description;
        this.workDate = LocalDate.now();
    }

    public WorkLog(
            int workLogID,
            int assignmentID,
            int technicianID,
            double timeSpent,
            String description,
            LocalDate workDate) {

        this(workLogID, assignmentID, technicianID, //Constructor Chaining 
            timeSpent, description);

        this.workDate = workDate;
    }


    public int getWorkLogID() {
        return workLogID;
    }

    public int getAssignmentID() {
        return assignmentID;
    }

    public int getTechnicianID() {
        return technicianID;
    }

    public double getTimeSpent() {
        return timeSpent;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

//there is no setters cause the worklog represents an operation that already happened 

}
