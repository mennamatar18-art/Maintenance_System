import java.util.ArrayList;
import java.util.List;

/** Time spent (from work logs) on completed tasks (Admin and Supervisor). */
public class CompletionTimeReport extends Report {

    public CompletionTimeReport(DataStore data) {
        super(data);
    }

    @Override
    public String getTitle() { return "Completion Time Report"; }

    @Override
    public String[] getColumns() {
        return new String[]{"Task ID", "Request Code", "Request Title", "Technician", "Hours Spent"};
    }

    @Override
    public String[] getAllowedRoles() { return new String[]{"Admin", "Supervisor"}; }

    private List<Task> completedTasks() {
        List<Task> list = new ArrayList<>();
        for (Task t : data.getTasks()) {
            if (t.isCompleted() && taskMatches(t)) {
                list.add(t);
            }
        }
        return list;
    }

    @Override
    public List<String[]> generate() {
        List<String[]> rows = new ArrayList<>();
        for (Task t : completedTasks()) {
            Request r = data.findRequest(t.getRequestCode());
            rows.add(new String[]{t.getTaskId(), r.getCode(), r.getTitle(), t.getTechnician(),
                    fmt(data.totalHoursForTask(t.getTaskId()))});
        }
        return rows;
    }

    @Override
    public String calculateStatistics() {
        List<Task> list = completedTasks();
        if (list.isEmpty()) {
            return "No completed tasks for the selected filters.";
        }
        double total = 0;
        double min = Double.MAX_VALUE;
        double max = 0;
        for (Task t : list) {
            double h = data.totalHoursForTask(t.getTaskId());
            total += h;
            min = Math.min(min, h);
            max = Math.max(max, h);
        }
        return "Completed tasks: " + list.size() + "\n"
                + "Total hours: " + fmt(total) + "\n"
                + "Average hours per task: " + fmt(total / list.size()) + "\n"
                + "Shortest task: " + fmt(min) + " h    Longest task: " + fmt(max) + " h";
    }
}
