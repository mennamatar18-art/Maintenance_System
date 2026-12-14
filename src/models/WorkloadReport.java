import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Pending and in-progress tasks for each technician (Supervisor).
 * "Pending" here means not started yet: status Pending or Assigned.
 */
public class WorkloadReport extends Report {

    public WorkloadReport(DataStore data) {
        super(data);
    }

    @Override
    public String getTitle() { return "Workload Report"; }

    @Override
    public String[] getColumns() {
        return new String[]{"Technician", "Pending Tasks", "In-Progress Tasks", "Total Open Tasks"};
    }

    @Override
    public String[] getAllowedRoles() { return new String[]{"Supervisor"}; }

    /** technician -> {pending, inProgress} */
    private Map<String, int[]> collect() {
        Map<String, int[]> map = new TreeMap<>();
        for (Task t : data.getTasks()) {
            if (taskMatches(t)) {
                int[] counts = map.computeIfAbsent(t.getTechnician(), k -> new int[2]);
                if (Status.PENDING.equalsIgnoreCase(t.getStatus())
                        || Status.ASSIGNED.equalsIgnoreCase(t.getStatus())) {
                    counts[0]++;
                } else if (Status.IN_PROGRESS.equalsIgnoreCase(t.getStatus())) {
                    counts[1]++;
                }
            }
        }
        return map;
    }

    @Override
    public List<String[]> generate() {
        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, int[]> e : collect().entrySet()) {
            int pending = e.getValue()[0];
            int inProgress = e.getValue()[1];
            rows.add(new String[]{e.getKey(), String.valueOf(pending), String.valueOf(inProgress),
                    String.valueOf(pending + inProgress)});
        }
        return rows;
    }

    @Override
    public String calculateStatistics() {
        Map<String, int[]> map = collect();
        if (map.isEmpty()) {
            return "No data for the selected filters.";
        }
        int totalPending = 0;
        int totalInProgress = 0;
        String busiest = "";
        int busiestLoad = -1;
        for (Map.Entry<String, int[]> e : map.entrySet()) {
            int load = e.getValue()[0] + e.getValue()[1];
            totalPending += e.getValue()[0];
            totalInProgress += e.getValue()[1];
            if (load > busiestLoad) {
                busiestLoad = load;
                busiest = e.getKey();
            }
        }
        return "Total pending tasks: " + totalPending + "\n"
                + "Total in-progress tasks: " + totalInProgress + "\n"
                + "Average open tasks per technician: " + fmt((double) (totalPending + totalInProgress) / map.size()) + "\n"
                + "Busiest technician: " + busiest + " (" + busiestLoad + " open tasks)";
    }
}
