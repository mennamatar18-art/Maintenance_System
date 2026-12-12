
package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RequestHistoryEntry {

    private String requestCode;
    private String action;
    private String oldStatus;
    private String newStatus;
    private String details;
    private LocalDateTime dateTime;

    public RequestHistoryEntry(
            String requestCode,
            String action,
            String oldStatus,
            String newStatus,
            String details) {

        this.requestCode = requestCode;
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.details = details;
        this.dateTime = LocalDateTime.now();
    }

    public RequestHistoryEntry(
            String requestCode,
            String action,
            String oldStatus,
            String newStatus,
            String details,
            LocalDateTime dateTime) {

        this.requestCode = requestCode;
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.details = details;
        this.dateTime = dateTime;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public String getAction() {
        return action;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String result = dateTime.format(formatter)
                + " | " + action;

        if (oldStatus != null && newStatus != null) {
            result += " | " + oldStatus + " -> " + newStatus;
        }

        if (details != null && !details.isEmpty()) {
            result += " | " + details;
        }

        return result;
    }
}

