
package models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceRequest {

    public static final String PENDING = "Pending";
    public static final String ASSIGNED = "Assigned";
    public static final String IN_PROGRESS = "In Progress";
    public static final String COMPLETED = "Completed";
    public static final String CANCELED = "Canceled";

    private String code;
    private String userId;
    private String title;
    private String description;
    private String location;
    private RequestType type;
    private String status;
    private LocalDate creationDate;
    private List<String> history = new ArrayList<>();

    // Constructor for creating a NEW request
    public MaintenanceRequest(
            String code,
            String userId,
            String title,
            String description,
            String location,
            RequestType type) {

        this.code = code;
        this.userId = userId;
        setTitle(title);
        this.description = description;
        this.location = location;
        this.type = type;

        this.status = PENDING;
        this.creationDate = LocalDate.now();

        history.add(creationDate + ": Created as " + PENDING);
    }

    // Constructor for RESTORING an existing request from a file
    public MaintenanceRequest(
            String code,
            String userId,
            String title,
            String description,
            String location,
            RequestType type,
            String status,
            LocalDate creationDate,
            List<String> history) {

        this.code = code;
        this.userId = userId;
        setTitle(title);
        this.description = description;
        this.location = location;
        this.type = type;

        this.status = status;
        this.creationDate = creationDate;

        this.history = new ArrayList<>(history);
    }

    public String getCode() {
        return code;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public RequestType getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    // Every status change is saved in the history
    public void setStatus(String newStatus) {

        if (newStatus == null ||
                !(newStatus.equals(PENDING)
                || newStatus.equals(ASSIGNED)
                || newStatus.equals(IN_PROGRESS)
                || newStatus.equals(COMPLETED)
                || newStatus.equals(CANCELED))) {

            throw new IllegalArgumentException("Invalid request status");
        }

        if (newStatus.equals(this.status)) {
            return;
        }

        history.add(
                LocalDate.now() + ": " + status + " -> " + newStatus
        );

        this.status = newStatus;
    }
}
