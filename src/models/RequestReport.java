package models;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Maintenance requests by date, type and status (Admin). */
public class RequestReport extends Report {

    public RequestReport(DataStore data) {
        super(data);
    }

    @Override
    public String getTitle() { return "Request Report"; }

    @Override
    public String[] getColumns() {
        return new String[]{"Code", "Title", "Type", "Location", "Creation Date", "Status"};
    }

    @Override
    public String[] getAllowedRoles() { return new String[]{"Admin"}; }

    private List<Request> matchingRequests() {
        List<Request> list = new ArrayList<>();
        for (Request r : data.getRequests()) {
            if (filter.isDateInRange(r.getCreationDate())
                    && ReportFilter.matches(filter.getType(), r.getType())
                    && ReportFilter.matches(filter.getStatus(), r.getStatus())) {
                list.add(r);
            }
        }
        list.sort(Comparator.comparing(Request::getCreationDate));
        return list;
    }

    @Override
    public List<String[]> generate() {
        List<String[]> rows = new ArrayList<>();
        for (Request r : matchingRequests()) {
            rows.add(new String[]{r.getCode(), r.getTitle(), r.getType(), r.getLocation(),
                    r.getCreationDate().toString(), r.getStatus()});
        }
        return rows;
    }

    @Override
    public String calculateStatistics() {
        List<Request> list = matchingRequests();
        Map<String, Integer> byStatus = new LinkedHashMap<>();
        for (String s : Status.ALL) {
            byStatus.put(s, 0);
        }
        Map<String, Integer> byType = new TreeMap<>();
        for (Request r : list) {
            byStatus.merge(r.getStatus(), 1, Integer::sum);
            byType.merge(r.getType(), 1, Integer::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Total requests: ").append(list.size()).append("\n");
        sb.append("By status: ");
        for (Map.Entry<String, Integer> e : byStatus.entrySet()) {
            sb.append(e.getKey()).append("=").append(e.getValue()).append("  ");
        }
        sb.append("\nBy type: ");
        if (byType.isEmpty()) {
            sb.append("-");
        }
        for (Map.Entry<String, Integer> e : byType.entrySet()) {
            sb.append(e.getKey()).append("=").append(e.getValue()).append("  ");
        }
        return sb.toString();
    }
}
