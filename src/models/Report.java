import java.util.Locale;

/**
 * Abstract parent of all reports (Abstraction + Inheritance).
 * Every report knows how to: generate its rows, calculate statistics, and who may view it.
 */
public abstract class Report {
    protected final DataStore data;
    protected ReportFilter filter = new ReportFilter();   // encapsulated, changed via setFilter

    public Report(DataStore data) {
        this.data = data;
    }

    public void setFilter(ReportFilter filter) {
        this.filter = (filter == null) ? new ReportFilter() : filter;
    }

    public abstract String getTitle();
    public abstract String[] getColumns();
    public abstract java.util.List<String[]> generate();
    public abstract String calculateStatistics();
    public abstract String[] getAllowedRoles();

    public boolean canBeViewedBy(String role) {
        for (String allowed : getAllowedRoles()) {
            if (allowed.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    /** Shared by the task-based reports: date/type come from the request, technician from the task. */
    protected boolean taskMatches(Task task) {
        Request request = data.findRequest(task.getRequestCode());
        if (request == null) {
            return false;
        }
        return filter.isDateInRange(request.getCreationDate())
                && ReportFilter.matches(filter.getType(), request.getType())
                && ReportFilter.matches(filter.getTechnician(), task.getTechnician());
    }

    protected static String fmt(double value) {
        return String.format(Locale.US, "%.1f", value);
    }
}
