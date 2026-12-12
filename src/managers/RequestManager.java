package managers;

import models.MaintenanceRequest;
import models.RequestType;
import java.util.ArrayList;
import java.util.List;

// Imports classes required for saving and retrieving request history records.
import models.RequestHistoryEntry;
import utils.RequestHistoryFileManager;
import java.io.IOException;
//END =====

public class RequestManager {
    private List<MaintenanceRequest> requests = new ArrayList<>();
    private int counter = 1;
    
     // Creates a manager responsible for storing and retrieving request history.
    private RequestHistoryFileManager historyFileManager =
        new RequestHistoryFileManager();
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
    //End
}
