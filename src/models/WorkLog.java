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

        if (timeSpent <= 0) {
            throw new IllegalArgumentException(
                "Time spent must be greater than zero."
            );
        }

        if (description == null || description.isBlank()) {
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

    // Getters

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

    // Display work log

    public void displayWorkLog() {

        System.out.println("Work Log ID: " + workLogID);
        System.out.println("Assignment ID: " + assignmentID);
        System.out.println("Technician ID: " + technicianID);
        System.out.println("Time Spent: " + timeSpent + " hours");
        System.out.println("Description: " + description);
        System.out.println("Work Date: " + workDate);
    }
}
