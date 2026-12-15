package models
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Number of tasks assigned to / completed by each technician (Supervisor). */
public class TechnicianReport extends Report {

    public TechnicianReport(DataStore data) {
        super(data);
    }

    @Override
    public String getTitle() { return "Technician Report"; }

    @Override
    public String[] getColumns() {
        return new String[]{"Technician", "Assigned Tasks", "Completed Tasks", "Completion Rate"};
    }

    @Override
    public String[] getAllowedRoles() { return new String[]{"Supervisor"}; }

    /** technician -> {assigned, completed} */
    private Map<String, int[]> collect() {
        Map<String, int[]> map = new TreeMap<>();
        for (Task t : data.getTasks()) {
            if (taskMatches(t)) {
                int[] counts = map.computeIfAbsent(t.getTechnician(), k -> new int[2]);
                counts[0]++;
                if (t.isCompleted()) {
                    counts[1]++;
                }
            }
        }
        return map;
    }

    private static double rate(int assigned, int completed) {
        return assigned == 0 ? 0 : 100.0 * completed / assigned;
    }

    @Override
    public List<String[]> generate() {
        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, int[]> e : collect().entrySet()) {
            int assigned = e.getValue()[0];
            int completed = e.getValue()[1];
            rows.add(new String[]{e.getKey(), String.valueOf(assigned), String.valueOf(completed),
                    fmt(rate(assigned, completed)) + "%"});
        }
        return rows;
    }

    @Override
    public String calculateStatistics() {
        Map<String, int[]> map = collect();
        if (map.isEmpty()) {
            return "No data for the selected filters.";
        }
        int totalAssigned = 0;
        int totalCompleted = 0;
        String best = "";
        int bestCompleted = -1;
        for (Map.Entry<String, int[]> e : map.entrySet()) {
            totalAssigned += e.getValue()[0];
            totalCompleted += e.getValue()[1];
            if (e.getValue()[1] > bestCompleted) {
                bestCompleted = e.getValue()[1];
                best = e.getKey();
            }
        }
        return "Technicians: " + map.size() + "\n"
                + "Total assigned tasks: " + totalAssigned + "\n"
                + "Total completed tasks: " + totalCompleted + "\n"
                + "Overall completion rate: " + fmt(rate(totalAssigned, totalCompleted)) + "%\n"
                + "Most completed tasks: " + best + " (" + bestCompleted + ")";
    }
}
