package managers;

import models.MaintenanceRequest;
import models.RequestType;
import java.util.ArrayList;
import java.util.List;

public class RequestManager {
    private List<MaintenanceRequest> requests = new ArrayList<>();
    private int counter = 1;

    // Create Request
    public MaintenanceRequest createRequest(String userId, String title, String description,
            String location, RequestType type) {
        String code = String.format("REQ-%03d", counter++);
        MaintenanceRequest r = new MaintenanceRequest(code, userId, title, description, location, type);
        requests.add(r);
        return r;
    }

    // Modify Request (only while Pending)
    public void modifyRequest(String code, String title, String description,
            String location, RequestType type) {
        MaintenanceRequest r = getRequest(code);
        if (!r.getStatus().equals(MaintenanceRequest.PENDING)) {
            throw new IllegalStateException("Only Pending requests can be modified");
        }
        r.setTitle(title);
        r.setDescription(description);
        r.setLocation(location);
        r.setType(type);
    }

    // Cancel Request (only while Pending or Assigned)
    public void cancelRequest(String code) {
        MaintenanceRequest r = getRequest(code);
        String s = r.getStatus();
        if (!s.equals(MaintenanceRequest.PENDING) && !s.equals(MaintenanceRequest.ASSIGNED)) {
            throw new IllegalStateException("Cannot cancel a request that is " + s);
        }
        r.setStatus(MaintenanceRequest.CANCELED);
    }

    // Used by the Task Assignment module to change the status
    public void updateStatus(String code, String newStatus) {
        getRequest(code).setStatus(newStatus);
    }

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
}