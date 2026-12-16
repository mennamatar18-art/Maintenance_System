package managers;

import java.time.LocalDate;
import java.util.*;
import models.*;
import enums.TaskPhase;

/** Builds the four reports from the system's existing managers. */
public class ReportManager {
    private final RequestManager requests;
    private final TaskManager tasks;
    private final UserManager users;
    private final String role;

    public ReportManager(RequestManager requests, TaskManager tasks,
                         UserManager users, String role) {
        this.requests = requests;
        this.tasks = tasks;
        this.users = users;
        this.role = role == null ? "" : role;
    }

    public String getRole() { return role; }

    public List<String> getAvailableReports() {
        List<String> result = new ArrayList<>();
        // Admin can inspect all four reports from one account.
        if (isAdmin()) {
            result.add("Request Report");
            result.add("Technician Report");
            result.add("Workload Report");
            result.add("Completion Time Report");
        } else if (isSupervisor()) {
            result.add("Technician Report");
            result.add("Workload Report");
            result.add("Completion Time Report");
        }
        return result;
    }

    public List<String> getTypes() {
        Set<String> values = new TreeSet<>();
        for (MaintenanceRequest r : requests.getAllRequests())
            if (r.getType() != null) values.add(r.getType().getName());
        return new ArrayList<>(values);
    }

    public List<String> getStatuses() {
        return Arrays.asList("Pending", "Assigned", "In Progress", "Completed", "Canceled");
    }

    public List<String> getTechnicians() {
        Set<String> values = new TreeSet<>();
        for (User u : users.getAllUsers())
            if (u instanceof Technician) values.add(u.getName());
        return new ArrayList<>(values);
    }

    public String[] getColumns(String report) {
        switch (report) {
            case "Request Report": return new String[]{"Request Code","Title","Type","Location","Creation Date","Status"};
            case "Technician Report": return new String[]{"Technician","Assigned Tasks","Completed Tasks"};
            case "Workload Report": return new String[]{"Technician","Pending Tasks","In-Progress Tasks","Total Open Tasks"};
            default: return new String[]{"Assignment ID","Request Code","Request Title","Technician","Hours Spent"};
        }
    }

    public List<String[]> generate(String report, LocalDate from, LocalDate to,
                                   String type, String status, String technician) {
        List<String[]> rows = new ArrayList<>();
        if (!getAvailableReports().contains(report)) throw new SecurityException("You cannot view this report.");
        if ("Request Report".equals(report)) {
            for (MaintenanceRequest r : requests.getAllRequests()) {
                String t = r.getType() == null ? "" : r.getType().getName();
                if (dateOk(r.getCreationDate(),from,to) && match(type,t) && match(status,r.getStatus()))
                    rows.add(new String[]{r.getCode(),r.getTitle(),t,r.getLocation(),
                            String.valueOf(r.getCreationDate()),r.getStatus()});
            }
            return rows;
        }

        Map<Integer,String> techNames = new HashMap<>();
        for (User u : users.getAllUsers()) techNames.put(u.getUserId(),u.getName());

        if ("Technician Report".equals(report) || "Workload Report".equals(report)) {
            Map<Integer,int[]> counts = new TreeMap<>();
            for (TaskAssignment a : tasks.getAllAssignments()) {
                MaintenanceRequest r = findRequest(a.getRequestID());
                if (r == null || !dateOk(r.getCreationDate(),from,to)) continue;
                String typeName = r.getType() == null ? "" : r.getType().getName();
                String name = techNames.getOrDefault(a.getTechnicianID(),"ID "+a.getTechnicianID());
                if (!match(type,typeName) || !match(technician,name) || !match(status,phaseStatus(a.getTaskPhase()))) continue;
                int[] c = counts.computeIfAbsent(a.getTechnicianID(),k -> new int[4]);
                c[0]++;
                if (a.getTaskPhase() == TaskPhase.COMPLETED) c[1]++;
                if (a.getTaskPhase() == TaskPhase.ASSIGNED) c[2]++;
                if (a.getTaskPhase() == TaskPhase.IN_PROGRESS) c[3]++;
            }
            for (Map.Entry<Integer,int[]> e : counts.entrySet()) {
                String name = techNames.getOrDefault(e.getKey(),"ID "+e.getKey());
                int[] c=e.getValue();
                if ("Technician Report".equals(report))
                    rows.add(new String[]{name,String.valueOf(c[0]),String.valueOf(c[1])});
                else {
                    int pending=c[2], progress=c[3];
                    rows.add(new String[]{name,String.valueOf(pending),String.valueOf(progress),String.valueOf(pending+progress)});
                }
            }
            return rows;
        }

        for (TaskAssignment a : tasks.getAllAssignments()) {
            if (a.getTaskPhase() != TaskPhase.COMPLETED) continue;
            MaintenanceRequest r=findRequest(a.getRequestID());
            if (r==null || !dateOk(r.getCreationDate(),from,to)) continue;
            String name=techNames.getOrDefault(a.getTechnicianID(),"ID "+a.getTechnicianID());
            String typeName=r.getType()==null?"":r.getType().getName();
            if (!match(type,typeName) || !match(technician,name) || !match(status,"Completed")) continue;
            rows.add(new String[]{String.valueOf(a.getAssignmentID()),r.getCode(),r.getTitle(),name,
                    String.format(Locale.US,"%.2f",tasks.getTotalTimeSpent(a.getAssignmentID()))});
        }
        return rows;
    }

    public String statistics(String report, List<String[]> rows) {
        if (rows.isEmpty()) return "No data for the selected filters.";
        if ("Request Report".equals(report)) {
            Map<String,Integer> counts=new TreeMap<>();
            for(String[] r:rows) counts.merge(r[5],1,Integer::sum);
            return "Total requests: "+rows.size()+"\nBy status: "+counts;
        }
        if ("Technician Report".equals(report)) {
            int assigned=0,completed=0;
            for(String[] r:rows){assigned+=Integer.parseInt(r[1]);completed+=Integer.parseInt(r[2]);}
            return "Technicians: "+rows.size()+"\nAssigned tasks: "+assigned+"\nCompleted tasks: "+completed;
        }
        if ("Workload Report".equals(report)) {
            int pending=0,progress=0;
            for(String[] r:rows){pending+=Integer.parseInt(r[1]);progress+=Integer.parseInt(r[2]);}
            return "Pending tasks: "+pending+"\nIn-progress tasks: "+progress+"\nTotal open tasks: "+(pending+progress);
        }
        double total=0;
        for(String[] r:rows) total+=Double.parseDouble(r[4]);
        return "Completed tasks: "+rows.size()+"\nTotal hours: "+String.format(Locale.US,"%.2f",total)
                +"\nAverage hours: "+String.format(Locale.US,"%.2f",total/rows.size());
    }

    private MaintenanceRequest findRequest(String code) {
        for(MaintenanceRequest r:requests.getAllRequests()) if(r.getCode().equals(code)) return r;
        return null;
    }
    private boolean isAdmin(){ return role.toLowerCase(Locale.ROOT).contains("admin"); }
    private boolean isSupervisor(){ return role.toLowerCase(Locale.ROOT).contains("supervisor"); }
    private static boolean match(String wanted,String actual){return wanted==null||wanted.isEmpty()||"All".equals(wanted)||wanted.equalsIgnoreCase(actual);}
    private static boolean dateOk(LocalDate d,LocalDate f,LocalDate t){return (f==null||!d.isBefore(f))&&(t==null||!d.isAfter(t));}
    private static String phaseStatus(TaskPhase p){
        if(p==TaskPhase.ASSIGNED)return "Assigned";
        if(p==TaskPhase.IN_PROGRESS)return "In Progress";
        if(p==TaskPhase.COMPLETED)return "Completed";
        return "Canceled";
    }
}


    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
