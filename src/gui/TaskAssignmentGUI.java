package gui;

import javax.swing.*; //java swing library
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import managers.TaskManager;
import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;

public class TaskAssignmentGUI extends JFrame { //Inheritance

    private final TaskManager manager; //object to use all methods of TaskManager

    // Assignment fields
    private JTextField requestIDField;
    private JTextField technicianIDField;
    private JTextField supervisorIDField;

    private JTextField assignmentIDField;
    private JTextField newTechnicianIDField;
    private JTextField reassignSupervisorIDField;

    private JTextField statusAssignmentIDField;
    private JTextField statusTechnicianIDField;
    private JComboBox<TaskPhase> statusBox; //drop down (in progress-canceld-completed)

    private JTextField searchTechnicianField;

    // Work Log fields
    private JTextField logAssignmentIDField;
    private JTextField logTechnicianIDField;
    private JTextField timeSpentField;
    private JTextField descriptionField;
    private JTextField totalTimeAssignmentField;

    // Tables
    private DefaultTableModel assignmentsModel;
    private DefaultTableModel workLogsModel;


    // Constructor
    public TaskAssignmentGUI(TaskManager manager) {

        this.manager = manager;

        setTitle("Maintenance System");
        setSize(1050, 700); // size of window
        setMinimumSize(new Dimension(850, 550)); //least size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //x for close
        setLocationRelativeTo(null); // the window starts at the middle

        setLayout(new BorderLayout()); //5 layout NORTH CENTER WEST SOUTH EAST

        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(); //tabs

        tabs.addTab("Task Assignments", createAssignmentsPanel());
        tabs.addTab("Work Logs", createWorkLogsPanel());

        add(tabs, BorderLayout.CENTER);

        // Show existing data when the GUI opens without clicking any buttons
        refreshAssignmentsTable();
        refreshWorkLogsTable();
    }


    // Header
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(36, 54, 75));
        panel.setBorder(
            BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        JLabel title = new JLabel("Maintenance System");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Task Assignment & Work Log");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 225, 235));

        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 5));
        labels.setOpaque(false);

        labels.add(title);
        labels.add(subtitle);

        panel.add(labels, BorderLayout.WEST);

        return panel;
    }


    // Assignments Tab
    private JPanel createAssignmentsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        panel.setBackground(new Color(245, 247, 250));


        // Assignments Table
        assignmentsModel = new DefaultTableModel(
            new String[]{
                "Assignment ID",
                "Request ID",
                "Technician ID",
                "Supervisor ID",
                "Date",
                "Status"
            },
            0 //0 rows
        ) {
            @Override //Anonymous Class
            public boolean isCellEditable(int row, int column) {
                return false; //no one can edit the table
            }
        };

        JTable assignmentsTable = new JTable(assignmentsModel);
        styleTable(assignmentsTable);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(
            BorderFactory.createTitledBorder("Task Assignments")
        );
        tablePanel.add(new JScrollPane(assignmentsTable)); //to scroll if the data is large


        // Forms
        JPanel formsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        formsPanel.setBackground(new Color(245, 247, 250));


        // Assign Task - Supervisor
        JPanel assignPanel = new JPanel(new GridLayout(4, 2, 6, 8));
        assignPanel.setBackground(Color.WHITE);
        assignPanel.setBorder(
            BorderFactory.createTitledBorder("Assign Task - Supervisor")
        );

        requestIDField = new JTextField();
        technicianIDField = new JTextField();
        supervisorIDField = new JTextField();

        JButton assignButton = createButton("Assign Task");

        assignPanel.add(new JLabel("Request ID:"));
        assignPanel.add(requestIDField);

        assignPanel.add(new JLabel("Technician ID:"));
        assignPanel.add(technicianIDField);

        assignPanel.add(new JLabel("Supervisor ID:"));
        assignPanel.add(supervisorIDField);

        assignPanel.add(new JLabel(""));
        assignPanel.add(assignButton);

        assignButton.addActionListener(e -> assignTask()); //if button clicked do the function assignTask


        // Reassign Task - Supervisor
        JPanel reassignPanel = new JPanel(new GridLayout(4, 2, 6, 8));
        reassignPanel.setBackground(Color.WHITE);
        reassignPanel.setBorder(
            BorderFactory.createTitledBorder("Reassign Task - Supervisor")
        );

        assignmentIDField = new JTextField();
        newTechnicianIDField = new JTextField();
        reassignSupervisorIDField = new JTextField();

        JButton reassignButton = createButton("Reassign Task");

        reassignPanel.add(new JLabel("Assignment ID:"));
        reassignPanel.add(assignmentIDField);

        reassignPanel.add(new JLabel("New Technician ID:"));
        reassignPanel.add(newTechnicianIDField);

        reassignPanel.add(new JLabel("Supervisor ID:"));
        reassignPanel.add(reassignSupervisorIDField);

        reassignPanel.add(new JLabel(""));
        reassignPanel.add(reassignButton);

        reassignButton.addActionListener(e -> reassignTask());


        // Update Status - Technician
        JPanel statusPanel = new JPanel(new GridLayout(4, 2, 6, 8));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(
            BorderFactory.createTitledBorder("Update Status - Technician")
        );

        statusAssignmentIDField = new JTextField();
        statusTechnicianIDField = new JTextField();

        statusBox = new JComboBox<>(
            new TaskPhase[]{
                TaskPhase.IN_PROGRESS,
                TaskPhase.COMPLETED,
                TaskPhase.CANCELED
            }
        );

        JButton updateStatusButton = createButton("Update Status");

        statusPanel.add(new JLabel("Assignment ID:"));
        statusPanel.add(statusAssignmentIDField);

        statusPanel.add(new JLabel("Technician ID:"));
        statusPanel.add(statusTechnicianIDField);

        statusPanel.add(new JLabel("New Status:"));
        statusPanel.add(statusBox);

        statusPanel.add(new JLabel(""));
        statusPanel.add(updateStatusButton);

        updateStatusButton.addActionListener(e -> updateTaskStatus());


        formsPanel.add(assignPanel);
        formsPanel.add(reassignPanel);
        formsPanel.add(statusPanel);


        // Search Technician's Tasks
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(
            BorderFactory.createTitledBorder("View Technician's Tasks")
        );

        searchTechnicianField = new JTextField(10);

        JButton searchButton = createButton("Find Tasks");
        JButton showAllButton = createButton("Show All");

        searchPanel.add(new JLabel("Technician ID:"));
        searchPanel.add(searchTechnicianField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        searchButton.addActionListener(e -> searchTechnicianTasks());

        showAllButton.addActionListener(e -> refreshAssignmentsTable());


        // Bottom Area
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(new Color(245, 247, 250));

        bottomPanel.add(formsPanel, BorderLayout.CENTER);
        bottomPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(tablePanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }


    // Assign Task
    private void assignTask() {

        try {

            int requestID = Integer.parseInt(
                requestIDField.getText().trim()
            );

            int technicianID = Integer.parseInt(
                technicianIDField.getText().trim()
            );

            int supervisorID = Integer.parseInt(
                supervisorIDField.getText().trim()
            );

            manager.assignTask(
                requestID,
                technicianID,
                supervisorID
            );

            refreshAssignmentsTable();

            requestIDField.setText("");
            technicianIDField.setText("");
            supervisorIDField.setText("");

            showMessage("Task assigned successfully.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Reassign Task
    private void reassignTask() {

        try {

            int assignmentID = Integer.parseInt(
                assignmentIDField.getText().trim()
            );

            int newTechnicianID = Integer.parseInt(
                newTechnicianIDField.getText().trim()
            );

            int supervisorID = Integer.parseInt(
                reassignSupervisorIDField.getText().trim()
            );

            manager.reassignTask(
                assignmentID,
                newTechnicianID,
                supervisorID
            );

            refreshAssignmentsTable();

            assignmentIDField.setText("");
            newTechnicianIDField.setText("");
            reassignSupervisorIDField.setText("");

            showMessage("Task reassigned successfully.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Update Task Status - Assigned Technician Only
    private void updateTaskStatus() {

        try {

            int assignmentID = Integer.parseInt(
                statusAssignmentIDField.getText().trim()
            );

            int technicianID = Integer.parseInt(
                statusTechnicianIDField.getText().trim()
            );

            TaskAssignment task = manager.getTaskByID(assignmentID);

            if (task.getTechnicianID() != technicianID) {
                throw new IllegalArgumentException(
                    "This task is not assigned to this technician."
                );
            }

            TaskPhase newStatus =
                (TaskPhase) statusBox.getSelectedItem(); //casting

            manager.updateTaskStatus(assignmentID, newStatus);

            refreshAssignmentsTable();

            statusAssignmentIDField.setText("");
            statusTechnicianIDField.setText("");

            showMessage("Task status updated successfully.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Search Tasks for a Technician
    private void searchTechnicianTasks() {

        try {

            int technicianID = Integer.parseInt(
                searchTechnicianField.getText().trim()
            );

            ArrayList<TaskAssignment> tasks =
                manager.getTasksForTechnician(technicianID);

            displayAssignments(tasks);

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Work Logs Tab
    private JPanel createWorkLogsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        panel.setBackground(new Color(245, 247, 250));


        // Add Work Log Form
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(
            BorderFactory.createTitledBorder("Add Work Log - Technician")
        );

        logAssignmentIDField = new JTextField();
        logTechnicianIDField = new JTextField();
        timeSpentField = new JTextField();
        descriptionField = new JTextField();

        form.add(new JLabel("Assignment ID:"));
        form.add(new JLabel("Technician ID:"));
        form.add(new JLabel("Time Spent (Hours):"));
        form.add(new JLabel("Description:"));

        form.add(logAssignmentIDField);
        form.add(logTechnicianIDField);
        form.add(timeSpentField);
        form.add(descriptionField);


        // Work Logs Table
        workLogsModel = new DefaultTableModel(
            new String[]{
                "Work Log ID",
                "Assignment ID",
                "Technician ID",
                "Time Spent",
                "Description",
                "Work Date"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable workLogsTable = new JTable(workLogsModel);
        styleTable(workLogsTable);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(
            BorderFactory.createTitledBorder("Work Logs")
        );
        tablePanel.add(new JScrollPane(workLogsTable));


        // Add Work Log Button
        JButton addLogButton = createButton("Add Work Log");

        addLogButton.addActionListener(e -> addWorkLog());


        // Calculate Total Time
        JPanel totalPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        totalPanel.setBackground(Color.WHITE);
        totalPanel.setBorder(
            BorderFactory.createTitledBorder("Calculate Total Time Spent")
        );

        totalTimeAssignmentField = new JTextField(10);

        JButton calculateButton = createButton("Calculate Hours");

        totalPanel.add(new JLabel("Assignment ID:"));
        totalPanel.add(totalTimeAssignmentField);
        totalPanel.add(calculateButton);

        calculateButton.addActionListener(e -> calculateTotalTime());


        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(new Color(245, 247, 250));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(245, 247, 250));
        buttonsPanel.add(addLogButton);

        bottomPanel.add(totalPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }


    // Add Work Log
    private void addWorkLog() {

        try {

            int assignmentID = Integer.parseInt(
                logAssignmentIDField.getText().trim()
            );

            int technicianID = Integer.parseInt(
                logTechnicianIDField.getText().trim()
            );

            double timeSpent = Double.parseDouble(
                timeSpentField.getText().trim()
            );

            String description = descriptionField.getText().trim();

            manager.addWorkLog(
                assignmentID,
                technicianID,
                timeSpent,
                description
            );

            refreshWorkLogsTable();

            logAssignmentIDField.setText("");
            logTechnicianIDField.setText("");
            timeSpentField.setText("");
            descriptionField.setText("");

            showMessage("Work Log added successfully.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Calculate Total Time Spent
    private void calculateTotalTime() {

        try {

            int assignmentID = Integer.parseInt(
                totalTimeAssignmentField.getText().trim()
            );

            double totalTime =
                manager.getTotalTimeSpent(assignmentID);

            showMessage(
                "Total Time Spent: " + totalTime + " Hours"
            );

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    // Refresh Assignments Table Automatically
    private void refreshAssignmentsTable() {

        displayAssignments(manager.getAllAssignments());
    }


    // Display Assignments in Table
    private void displayAssignments(
            ArrayList<TaskAssignment> tasks) {

        assignmentsModel.setRowCount(0);

        for (TaskAssignment task : tasks) {

            assignmentsModel.addRow(new Object[]{
                task.getAssignmentID(),
                task.getRequestID(),
                task.getTechnicianID(),
                task.getSupervisorID(),
                task.getAssignmentDate(),
                task.getTaskPhase()
            });
        }
    }


    // Refresh Work Logs Table Automatically
    private void refreshWorkLogsTable() {

        workLogsModel.setRowCount(0);

        for (WorkLog log : manager.getAllWorkLogs()) {

            workLogsModel.addRow(new Object[]{
                log.getWorkLogID(),
                log.getAssignmentID(),
                log.getTechnicianID(),
                log.getTimeSpent(),
                log.getDescription(),
                log.getWorkDate()
            });
        }
    }


    // Table Design
    private void styleTable(JTable table) {

        table.setRowHeight(28);

        table.setFont(new Font("Arial", Font.PLAIN, 12));

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(
            new Color(230, 235, 242)
        );

        table.getTableHeader().setForeground(
            new Color(36, 54, 75)
        );

        table.setSelectionBackground(
            new Color(215, 230, 245)
        );

        table.setGridColor(new Color(230, 235, 242));

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
    }


    // Button Design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(new Color(36, 110, 180));
        button.setForeground(Color.WHITE);

        button.setFont(new Font("Arial", Font.BOLD, 12));

        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }


    // Success Message
    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Maintenance System", //title of the succesfull message
            JOptionPane.INFORMATION_MESSAGE // class from swing
        );
    }


    // Error Message
    private void showError(String message) {

        if (message == null || message.isBlank()) {
            message = "An unexpected error occurred.";
        }

        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }


    // Main Method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TaskManager manager = new TaskManager();

            TaskAssignmentGUI gui =
                new TaskAssignmentGUI(manager);

            gui.setVisible(true); //without it the window wont appear
        });
    }
}