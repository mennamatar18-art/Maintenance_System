package managers;

import models.MaintenanceRequest;
import models.RequestType;
import java.util.ArrayList;
import java.util.List;

// Imports classes required for saving and retrieving request history records.
import models.RequestHistoryEntry;
import utils.RequestHistoryFileManager;
import java.io.IOException;
import utils.FileManager;
import java.time.LocalDate;
import java.util.Base64;
//END =====

public class RequestManager {
    private List<MaintenanceRequest> requests = new ArrayList<>();
    private int counter = 1;
    
     // Creates a manager responsible for storing and retrieving request history.
    private RequestHistoryFileManager historyFileManager =
        new RequestHistoryFileManager();
    // Loads previously saved requests when the manager is created.
    public RequestManager() {
        loadRequests();
    }
    // END =====

    // Create Request
    public MaintenanceRequest createRequest(String userId, String title, String description,
            String location, RequestType type) {
        String code = String.format("REQ-%03d", counter++);
        MaintenanceRequest r = new MaintenanceRequest(code, userId, title, description, location, type);
        requests.add(r);

        // Records the creation of a new maintenance request.
        recordHistory(code, "CREATED", "N/A",
            r.getStatus(), "New request created");
        // Saves the updated requests list to the file.
        saveRequests();
        //End===
        return r;
    }

    // Modify Request (only while Pending)
    public void modifyRequest(String code, String title, String description,
            String location, RequestType type) {
        MaintenanceRequest r = getRequest(code);
        // Stores the request status before modifying its information.
        String oldStatus = r.getStatus();
        //End===
        
        if (!r.getStatus().equals(MaintenanceRequest.PENDING)) {
            throw new IllegalStateException("Only Pending requests can be modified");
        }
        r.setTitle(title);
        r.setDescription(description);
        r.setLocation(location);
        r.setType(type);
        
        // Records the modification made to the maintenance request.
        recordHistory(code, "MODIFIED", oldStatus,
        r.getStatus(), "Request information modified");
        // Saves the modified request information.
        saveRequests();
        //End===
    }

    // Cancel Request (only while Pending or Assigned)
    public void cancelRequest(String code) {
        MaintenanceRequest r = getRequest(code);
        String s = r.getStatus();
        if (!s.equals(MaintenanceRequest.PENDING) && !s.equals(MaintenanceRequest.ASSIGNED)) {
            throw new IllegalStateException("Cannot cancel a request that is " + s);
        }
        // Stores the previous status before canceling the request/Start===.
        String oldStatus = r.getStatus();

        r.setStatus(MaintenanceRequest.CANCELED);

        // Records the cancellation of the maintenance request.
        recordHistory(code, "CANCELED", oldStatus,
            r.getStatus(), "Request canceled");
        // Saves the canceled request.
        saveRequests();
        //End===
    }

    // Used by the Task Assignment module to change the status
    //Start===
    public void updateStatus(String code, String newStatus) {

        MaintenanceRequest r = getRequest(code);

        // Saves the previous status before applying the new status.
        String oldStatus = r.getStatus();

        r.setStatus(newStatus);

        // Records the transition from the previous status to the new status.
        recordHistory(code, "STATUS_CHANGED", oldStatus,
            r.getStatus(), "Request status updated");
        // Saves the updated request status.
        saveRequests();
    }
    //End===

    // View / Track Requests
    public List<MaintenanceRequest> getAllRequests() {
        return requests;
    }

    public List<MaintenanceRequest> getRequestsByUser(String userId) {
        List<MaintenanceRequest> result = new ArrayList<>();
        for (MaintenanceRequest r : requests) {
            if (r.getUserId().equals(userId))
                result.add(r);
        }
        return result;
    }

    // Search Requests (empty keyword = all)
    public List<MaintenanceRequest> searchRequests(String keyword) {
        List<MaintenanceRequest> result = new ArrayList<>();
        String k = keyword.trim().toLowerCase();
        for (MaintenanceRequest r : requests) {
            String text = (r.getTitle() + " " + r.getDescription()).toLowerCase();
            if (text.contains(k))
                result.add(r);
        }
        return result;
    }

    public MaintenanceRequest getRequest(String code) {
        for (MaintenanceRequest r : requests) {
            if (r.getCode().equals(code))
                return r;
        }
        throw new IllegalArgumentException("Request " + code + " not found");
    }

    // Creates a history record for a request event and saves it to the history file.
    private void recordHistory(String requestCode, String action,
            String oldStatus, String newStatus, String details) {

        RequestHistoryEntry entry = new RequestHistoryEntry(
                requestCode, action, oldStatus, newStatus, details);

        try {
            historyFileManager.saveEntry(entry);
        } catch (IOException ex) {
            System.err.println("Failed to save request history: "
                    + ex.getMessage());
        }
    }
    //End===

    // Retrieves all history records associated with a specific request code.
    public List<RequestHistoryEntry> getRequestHistory(String code) {

        try {
            return historyFileManager.loadHistoryByRequest(code);
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Could not load request history", ex);
        }
    }
    
// Saves all maintenance requests to a text file.
private void saveRequests() {

    List<String> lines = new ArrayList<>();

    for (MaintenanceRequest r : requests) {

        String typeId = "-1";
        String typeName = "";

        if (r.getType() != null) {
            typeId = String.valueOf(r.getType().getId());
            typeName = r.getType().getName();
        }

        String line =
                encode(r.getCode()) + "|" +
                encode(r.getUserId()) + "|" +
                encode(r.getTitle()) + "|" +
                encode(r.getDescription()) + "|" +
                encode(r.getLocation()) + "|" +
                typeId + "|" +
                encode(typeName) + "|" +
                encode(r.getStatus()) + "|" +
                r.getCreationDate().toString() + "|" +
                encodeHistory(r.getHistory());

        lines.add(line);
    }

    FileManager.saveList("data/requests.txt", lines);
}

// Loads previously saved maintenance requests.
private void loadRequests() {

    List<String> lines =
            FileManager.loadList("data/requests.txt");

    for (String line : lines) {

        try {
            String[] parts = line.split("\\|", -1);

            if (parts.length != 10) {
                continue;
            }

            String code = decode(parts[0]);
            String userId = decode(parts[1]);
            String title = decode(parts[2]);
            String description = decode(parts[3]);
            String location = decode(parts[4]);

            int typeId = Integer.parseInt(parts[5]);
            String typeName = decode(parts[6]);

            RequestType type = null;

            if (typeId != -1) {
                type = new RequestType(typeId, typeName);
            }

            String status = decode(parts[7]);
            LocalDate creationDate =
                    LocalDate.parse(parts[8]);

            List<String> history =
                    decodeHistory(parts[9]);

            MaintenanceRequest request =
                    new MaintenanceRequest(
                            code,
                            userId,
                            title,
                            description,
                            location,
                            type,
                            status,
                            creationDate,
                            history
                    );

            requests.add(request);

            updateCounter(code);

        } catch (Exception ex) {
            System.err.println(
                    "Could not load request: " + ex.getMessage());
        }
    }
}

// Updates the counter to avoid generating duplicate request codes.
private void updateCounter(String code) {

    try {
        int number =
                Integer.parseInt(code.substring(4));

        if (number >= counter) {
            counter = number + 1;
        }

    } catch (Exception ex) {
        System.err.println("Invalid request code: " + code);
    }
}

// Encodes text before saving it to the file.
private String encode(String value) {

    if (value == null) {
        value = "";
    }

    return Base64.getEncoder().encodeToString(
            value.getBytes(java.nio.charset.StandardCharsets.UTF_8)
    );
}

// Decodes text after reading it from the file.
private String decode(String value) {

    return new String(
            Base64.getDecoder().decode(value),
            java.nio.charset.StandardCharsets.UTF_8
    );
}

// Encodes the request's internal history list.
private String encodeHistory(List<String> history) {

    List<String> encodedHistory = new ArrayList<>();

    for (String item : history) {
        encodedHistory.add(encode(item));
    }

    return String.join("~", encodedHistory);
}

// Decodes the request's internal history list.
private List<String> decodeHistory(String value) {

    List<String> history = new ArrayList<>();

    if (value == null || value.isEmpty()) {
        return history;
    }

    String[] items = value.split("~", -1);

    for (String item : items) {
        history.add(decode(item));
    }

    return history;
}

    //End
}
