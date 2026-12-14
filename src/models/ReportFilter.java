import java.time.LocalDate;

/** The filter options the user can choose. A null/empty value means "no filter". */
public class ReportFilter {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String type;
    private String status;
    private String technician;

    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTechnician() { return technician; }
    public void setTechnician(String technician) { this.technician = technician; }

    public boolean isDateInRange(LocalDate date) {
        if (fromDate != null && date.isBefore(fromDate)) {
            return false;
        }
        if (toDate != null && date.isAfter(toDate)) {
            return false;
        }
        return true;
    }

    /** True if no value was chosen, or the chosen value equals the actual one. */
    public static boolean matches(String wanted, String actual) {
        return wanted == null || wanted.isEmpty() || wanted.equalsIgnoreCase(actual);
    }
}
