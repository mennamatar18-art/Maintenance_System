package managers;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controls all reports: generate, filter, calculate statistics.
 * It also checks that the logged-in role is allowed to see each report (User Authorization).
 */
public class ReportManager {
    private final DataStore data;
    private final String role;
    private final Map<String, Report> reports = new LinkedHashMap<>();

    public ReportManager(DataStore data, String role) {
        this.data = data;
        this.role = role;
        // Polymorphism: all reports are stored and used as "Report"
        register(new RequestReport(data));
        register(new TechnicianReport(data));
        register(new WorkloadReport(data));
        register(new CompletionTimeReport(data));
    }

    private void register(Report report) {
        reports.put(report.getTitle(), report);
    }

    public DataStore getDataStore() { return data; }
    public String getRole() { return role; }

    /** Names of the reports this role is allowed to open. */
    public List<String> getAvailableReports() {
        List<String> names = new ArrayList<>();
        for (Report r : reports.values()) {
            if (r.canBeViewedBy(role)) {
                names.add(r.getTitle());
            }
        }
        return names;
    }

    private Report getReport(String name) {
        Report report = reports.get(name);
        if (report == null) {
            throw new IllegalArgumentException("Unknown report: " + name);
        }
        if (!report.canBeViewedBy(role)) {
            throw new SecurityException("Role '" + role + "' is not allowed to view: " + name);
        }
        return report;
    }

    public String[] getColumns(String name) {
        return getReport(name).getColumns();
    }

    /** Generate Reports */
    public List<String[]> generateReport(String name) {
        return getReport(name).generate();
    }

    /** Filter Reports: apply the filter, then generate. */
    public List<String[]> filterReport(String name, ReportFilter filter) {
        Report report = getReport(name);
        report.setFilter(filter);
        return report.generate();
    }

    /** Calculate Statistics (uses the last filter that was set). */
    public String calculateStatistics(String name) {
        return getReport(name).calculateStatistics();
    }

    /** Saves the report (with the last filter) and its statistics to a CSV file. */
    public void saveToFile(String name, String path) throws IOException {
        Report report = getReport(name);
        try (PrintWriter out = new PrintWriter(path, "UTF-8")) {
            out.println(csv(report.getTitle()));
            out.println(joinCsv(report.getColumns()));
            for (String[] row : report.generate()) {
                out.println(joinCsv(row));
            }
            out.println();
            for (String line : report.calculateStatistics().split("\n")) {
                out.println(csv(line));
            }
        }
    }

    private static String joinCsv(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(csv(values[i]));
        }
        return sb.toString();
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
