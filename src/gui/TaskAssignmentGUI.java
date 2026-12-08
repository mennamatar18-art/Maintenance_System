
package gui;

// ============================================
// IMPORTS
// ============================================

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import managers.TaskManager;
import models.TaskAssignment;
import models.WorkLog;
import enums.TaskPhase;


// ============================================
// MAIN GUI CLASS
// ============================================

public class TaskAssignmentGUI extends JFrame {

    // ========================================
    // 1. MANAGER
    // ========================================

    private TaskManager taskManager = new TaskManager();


    // ========================================
    // 2. ASSIGNMENT INPUT FIELDS
    // ========================================

    private JTextField requestIDField;
    private JTextField technicianIDField;
    private JTextField supervisorIDField;

    private JTextField selectedAssignmentIDField;
    private JTextField newTechnicianIDField;
    private JTextField newSupervisorIDField;

    private JComboBox<TaskPhase> statusComboBox;


    // ========================================
    // 3. WORK LOG INPUT FIELDS
    // ========================================

    private JTextField workAssignmentIDField;
    private JTextField workTechnicianIDField;
    private JTextField timeSpentField;
    private JTextField descriptionField;

    private JTextField totalTimeAssignmentIDField;


    // ========================================
    // 4. TABLES
    // ========================================

    private JTable assignmentsTable;
    private JTable workLogsTable;

    private DefaultTableModel assignmentsModel;
    private DefaultTableModel workLogsModel;


    // ========================================
    // 5. STATISTICS LABELS
    // ========================================

    private JLabel totalTasksLabel;
    private JLabel inProgressLabel;
    private JLabel completedLabel;


    // ========================================
    // 6. CONSTRUCTOR
    // ========================================

    public TaskAssignmentGUI() {

        setTitle("Maintenance System - Task Management");

        setSize(1100, 750);

        setMinimumSize(new Dimension(850, 600));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(
            new Color(245, 247, 250)
        );

        // Main Header
        add(createHeader(), BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
            "Assignments",
            createAssignmentsPanel()
        );

        tabs.addTab(
            "Work Logs",
            createWorkLogsPanel()
        );

        add(tabs, BorderLayout.CENTER);

        // Initial data
        refreshAssignmentsTable();

        refreshWorkLogsTable();

        updateStatistics();
    }


    // ========================================
    // 7. HEADER
    // ========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(new Color(36, 54, 75));

        header.setBorder(
            BorderFactory.createEmptyBorder(
                18, 25, 18, 25
            )
        );

        JLabel title = new JLabel("Maintenance System");

        title.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Task Assignment Management"
        );

        subtitle.setForeground(
            new Color(210, 220, 235)
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        JPanel textPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        textPanel.setOpaque(false);

        textPanel.add(title);

        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }


    // ========================================
    // 8. ASSIGNMENTS MAIN PANEL
    // ========================================

    private JPanel createAssignmentsPanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        panel.setBackground(new Color(245, 247, 250));

        // Statistics
        panel.add(
            createStatisticsPanel(),
            BorderLayout.NORTH
        );

        // Table
        panel.add(
            createAssignmentsTablePanel(),
            BorderLayout.CENTER
        );

        // Operations
        panel.add(
            createAssignmentOperationsPanel(),
            BorderLayout.SOUTH
        );

        return panel;
    }


    // ========================================
    // 9. STATISTICS PANEL
    // ========================================

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        panel.setBackground(
            new Color(245, 247, 250)
        );

        totalTasksLabel = new JLabel("0");

        inProgressLabel = new JLabel("0");

        completedLabel = new JLabel("0");

        panel.add(
            createStatCard(
                "Total Assignments",
                totalTasksLabel
            )
        );

        panel.add(
            createStatCard(
                "In Progress",
                inProgressLabel
            )
        );

        panel.add(
            createStatCard(
                "Completed",
                completedLabel
            )
        );

        return panel;
    }


    private JPanel createStatCard(
            String title,
            JLabel valueLabel) {

        JPanel card = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 238)
                ),
                BorderFactory.createEmptyBorder(
                    12, 15, 12, 15
                )
            )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setForeground(
            new Color(100, 110, 125)
        );

        titleLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        valueLabel.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        valueLabel.setForeground(
            new Color(36, 54, 75)
        );

        card.add(titleLabel);

        card.add(valueLabel);

        return card;
    }


    // ========================================
    // 10. ASSIGNMENTS TABLE
    // ========================================

    private JPanel createAssignmentsTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 238)
                ),
                BorderFactory.createEmptyBorder(
                    12, 12, 12, 12
                )
            )
        );

        JLabel title = new JLabel("All Assignments");

        title.setFont(
            new Font("Arial", Font.BOLD, 17)
        );

        assignmentsModel = new DefaultTableModel(
            new String[] {
                "Assignment ID",
                "Request ID",
                "Technician ID",
                "Supervisor ID",
                "Assignment Date",
                "Status"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        assignmentsTable = new JTable(assignmentsModel);

        styleTable(assignmentsTable);

        // Select a row to fill Assignment ID
        assignmentsTable.getSelectionModel()
            .addListSelectionListener(event -> {

                if (!event.getValueIsAdjusting()) {

                    int row = assignmentsTable.getSelectedRow();

                    if (row != -1) {

                        selectedAssignmentIDField.setText(
                            assignmentsTable.getValueAt(
                                row, 0
                            ).toString()
                        );

                        TaskPhase currentStatus =
                            TaskPhase.valueOf(
                                assignmentsTable.getValueAt(
                                    row, 5
                                ).toString()
                            );

                        statusComboBox.setSelectedItem(
                            currentStatus
                        );
                    }
                }
            });

        JScrollPane scrollPane = new JScrollPane(
            assignmentsTable
        );

        panel.add(title, BorderLayout.NORTH);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    // ========================================
    // 11. ASSIGNMENT OPERATIONS PANEL
    // ========================================

    private JPanel createAssignmentOperationsPanel() {

        JPanel mainPanel = new JPanel(
            new GridLayout(2, 1, 0, 10)
        );

        mainPanel.setBackground(
            new Color(245, 247, 250)
        );

        // New Assignment Form
        JPanel assignPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        assignPanel.setBackground(Color.WHITE);

        assignPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Assign New Task"
            )
        );

        JPanel fieldsPanel = new JPanel(
            new GridLayout(2, 3, 10, 5)
        );

        fieldsPanel.setBackground(Color.WHITE);

        requestIDField = new JTextField();

        technicianIDField = new JTextField();

        supervisorIDField = new JTextField();

        fieldsPanel.add(new JLabel("Request ID"));

        fieldsPanel.add(new JLabel("Technician ID"));

        fieldsPanel.add(new JLabel("Supervisor ID"));

        fieldsPanel.add(requestIDField);

        fieldsPanel.add(technicianIDField);

        fieldsPanel.add(supervisorIDField);

        JButton assignButton = createButton(
            "Assign Task",
            new Color(36, 110, 180)
        );

        assignButton.addActionListener(
            event -> assignTask()
        );

        assignPanel.add(
            fieldsPanel,
            BorderLayout.CENTER
        );

        assignPanel.add(
            assignButton,
            BorderLayout.SOUTH
        );


        // Reassign and Status Operations
        JPanel operationsPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        operationsPanel.setBackground(Color.WHITE);

        operationsPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Manage Selected Assignment"
            )
        );

        selectedAssignmentIDField = new JTextField(5);

        newTechnicianIDField = new JTextField(5);

        newSupervisorIDField = new JTextField(5);

        statusComboBox = new JComboBox<>(
            TaskPhase.values()
        );

        JButton reassignButton = createButton(
            "Reassign",
            new Color(50, 130, 100)
        );

        JButton updateButton = createButton(
            "Update Status",
            new Color(120, 90, 170)
        );

        JButton refreshButton = createButton(
            "Refresh",
            new Color(100, 110, 125)
        );

        operationsPanel.add(
            new JLabel("Assignment ID:")
        );

        operationsPanel.add(
            selectedAssignmentIDField
        );

        operationsPanel.add(
            new JLabel("New Technician:")
        );

        operationsPanel.add(
            newTechnicianIDField
        );

        operationsPanel.add(
            new JLabel("Supervisor:")
        );

        operationsPanel.add(
            newSupervisorIDField
        );

        operationsPanel.add(reassignButton);

        operationsPanel.add(
            new JLabel("New Status:")
        );

        operationsPanel.add(statusComboBox);

        operationsPanel.add(updateButton);

        operationsPanel.add(refreshButton);

        reassignButton.addActionListener(
            event -> reassignTask()
        );

        updateButton.addActionListener(
            event -> updateTaskStatus()
        );

        refreshButton.addActionListener(
            event -> refreshAssignmentsTable()
        );

        mainPanel.add(assignPanel);

        mainPanel.add(operationsPanel);

        return mainPanel;
    }


    // ========================================
    // 12. ASSIGN TASK
    // ========================================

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

            TaskAssignment task =
                taskManager.assignTask(
                    requestID,
                    technicianID,
                    supervisorID
                );

            refreshAssignmentsTable();

            updateStatistics();

            requestIDField.setText("");

            technicianIDField.setText("");

            supervisorIDField.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Task assigned successfully!\n" +
                "Assignment ID: " +
                task.getAssignmentID(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            showError(
                "Please enter valid numeric IDs."
            );

        } catch (Exception exception) {

            showError(exception.getMessage());
        }
    }


    // ========================================
    // 13. REASSIGN TASK
    // ========================================

    private void reassignTask() {

        try {

            int assignmentID = Integer.parseInt(
                selectedAssignmentIDField.getText().trim()
            );

            int newTechnicianID = Integer.parseInt(
                newTechnicianIDField.getText().trim()
            );

            int supervisorID = Integer.parseInt(
                newSupervisorIDField.getText().trim()
            );

            taskManager.reassignTask(
                assignmentID,
                newTechnicianID,
                supervisorID
            );

            refreshAssignmentsTable();

            newTechnicianIDField.setText("");

            newSupervisorIDField.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Assignment updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            showError(
                "Please enter valid numeric IDs."
            );

        } catch (Exception exception) {

            showError(exception.getMessage());
        }
    }


    // ========================================
    // 14. UPDATE TASK STATUS
    // ========================================

    private void updateTaskStatus() {

        try {

            int assignmentID = Integer.parseInt(
                selectedAssignmentIDField.getText().trim()
            );

            TaskPhase newStatus =
                (TaskPhase) statusComboBox.getSelectedItem();

            taskManager.updateTaskStatus(
                assignmentID,
                newStatus
            );

            refreshAssignmentsTable();

            updateStatistics();

            JOptionPane.showMessageDialog(
                this,
                "Task status updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            showError(
                "Please select an assignment first."
            );

        } catch (Exception exception) {

            showError(exception.getMessage());
        }
    }


    // ========================================
    // 15. WORK LOGS MAIN PANEL
    // ========================================

    private JPanel createWorkLogsPanel() {

        JPanel panel = new JPanel(
            new BorderLayout(12, 12)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );

        panel.setBackground(
            new Color(245, 247, 250)
        );

        panel.add(
            createWorkLogForm(),
            BorderLayout.NORTH
        );

        panel.add(
            createWorkLogsTablePanel(),
            BorderLayout.CENTER
        );

        panel.add(
            createTotalTimePanel(),
            BorderLayout.SOUTH
        );

        return panel;
    }


    // ========================================
    // 16. ADD WORK LOG FORM
    // ========================================

    private JPanel createWorkLogForm() {

        JPanel panel = new JPanel(
            new BorderLayout(10, 10)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createTitledBorder(
                "Add New Work Log"
            )
        );

        JPanel fieldsPanel = new JPanel(
            new GridLayout(2, 4, 10, 5)
        );

        fieldsPanel.setBackground(Color.WHITE);

        workAssignmentIDField = new JTextField();

        workTechnicianIDField = new JTextField();

        timeSpentField = new JTextField();

        descriptionField = new JTextField();

        fieldsPanel.add(
            new JLabel("Assignment ID")
        );

        fieldsPanel.add(
            new JLabel("Technician ID")
        );

        fieldsPanel.add(
            new JLabel("Time Spent (Hours)")
        );

        fieldsPanel.add(
            new JLabel("Description")
        );

        fieldsPanel.add(workAssignmentIDField);

        fieldsPanel.add(workTechnicianIDField);

        fieldsPanel.add(timeSpentField);

        fieldsPanel.add(descriptionField);

        JButton addLogButton = createButton(
            "Add Work Log",
            new Color(36, 110, 180)
        );

        addLogButton.addActionListener(
            event -> addWorkLog()
        );

        panel.add(fieldsPanel, BorderLayout.CENTER);

        panel.add(addLogButton, BorderLayout.SOUTH);

        return panel;
    }


    // ========================================
    // 17. ADD WORK LOG
    // ========================================

    private void addWorkLog() {

        try {

            int assignmentID = Integer.parseInt(
                workAssignmentIDField.getText().trim()
            );

            int technicianID = Integer.parseInt(
                workTechnicianIDField.getText().trim()
            );

            double timeSpent = Double.parseDouble(
                timeSpentField.getText().trim()
            );

            String description =
                descriptionField.getText().trim();

            WorkLog log = taskManager.addWorkLog(
                assignmentID,
                technicianID,
                timeSpent,
                description
            );

            refreshWorkLogsTable();

            workAssignmentIDField.setText("");

            workTechnicianIDField.setText("");

            timeSpentField.setText("");

            descriptionField.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Work Log added successfully!\n" +
                "Work Log ID: " + log.getWorkLogID(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            showError(
                "Please enter valid numeric values."
            );

        } catch (Exception exception) {

            showError(exception.getMessage());
        }
    }


    // ========================================
    // 18. WORK LOGS TABLE
    // ========================================

    private JPanel createWorkLogsTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 238)
                ),
                BorderFactory.createEmptyBorder(
                    12, 12, 12, 12
                )
            )
        );

        JLabel title = new JLabel("All Work Logs");

        title.setFont(
            new Font("Arial", Font.BOLD, 17)
        );

        workLogsModel = new DefaultTableModel(
            new String[] {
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
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        workLogsTable = new JTable(workLogsModel);

        styleTable(workLogsTable);

        JScrollPane scrollPane = new JScrollPane(
            workLogsTable
        );

        panel.add(title, BorderLayout.NORTH);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    // ========================================
    // 19. TOTAL TIME PANEL
    // ========================================

    private JPanel createTotalTimePanel() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createTitledBorder(
                "Calculate Total Work Time"
            )
        );

        totalTimeAssignmentIDField = new JTextField(8);

        JButton calculateButton = createButton(
            "Calculate Total Hours",
            new Color(50, 130, 100)
        );

        calculateButton.addActionListener(
            event -> calculateTotalTime()
        );

        panel.add(
            new JLabel("Assignment ID:")
        );

        panel.add(totalTimeAssignmentIDField);

        panel.add(calculateButton);

        return panel;
    }


    // ========================================
    // 20. CALCULATE TOTAL TIME
    // ========================================

    private void calculateTotalTime() {

        try {

            int assignmentID = Integer.parseInt(
                totalTimeAssignmentIDField.getText().trim()
            );

            double totalTime =
                taskManager.getTotalTimeSpent(
                    assignmentID
                );

            JOptionPane.showMessageDialog(
                this,
                "Total Time Spent: " +
                totalTime + " Hours",
                "Work Summary",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            showError(
                "Please enter a valid Assignment ID."
            );

        } catch (Exception exception) {

            showError(exception.getMessage());
        }
    }


    // ========================================
    // 21. REFRESH ASSIGNMENTS TABLE
    // ========================================

    private void refreshAssignmentsTable() {

        assignmentsModel.setRowCount(0);

        for (TaskAssignment task :
                taskManager.getAllAssignments()) {

            assignmentsModel.addRow(
                new Object[] {

                    task.getAssignmentID(),

                    task.getRequestID(),

                    task.getTechnicianID(),

                    task.getSupervisorID(),

                    task.getAssignmentDate(),

                    task.getTaskPhase()
                }
            );
        }

        updateStatistics();
    }


    // ========================================
    // 22. REFRESH WORK LOGS TABLE
    // ========================================

    private void refreshWorkLogsTable() {

        workLogsModel.setRowCount(0);

        for (WorkLog log :
                taskManager.getAllWorkLogs()) {

            workLogsModel.addRow(
                new Object[] {

                    log.getWorkLogID(),

                    log.getAssignmentID(),

                    log.getTechnicianID(),

                    log.getTimeSpent(),

                    log.getDescription(),

                    log.getWorkDate()
                }
            );
        }
    }


    // ========================================
    // 23. UPDATE STATISTICS
    // ========================================

    private void updateStatistics() {

        int total = taskManager
            .getAllAssignments().size();

        int inProgress = taskManager
            .getTasksByStatus(
                TaskPhase.IN_PROGRESS
            ).size();

        int completed = taskManager
            .getTasksByStatus(
                TaskPhase.COMPLETED
            ).size();

        totalTasksLabel.setText(
            String.valueOf(total)
        );

        inProgressLabel.setText(
            String.valueOf(inProgress)
        );

        completedLabel.setText(
            String.valueOf(completed)
        );
    }


    // ========================================
    // 24. TABLE STYLING
    // ========================================

    private void styleTable(JTable table) {

        table.setRowHeight(28);

        table.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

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

        table.setGridColor(
            new Color(230, 235, 242)
        );

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
    }


    // ========================================
    // 25. BUTTON CREATION
    // ========================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        button.setFocusPainted(false);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }


    // ========================================
    // 26. ERROR MESSAGE
    // ========================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }


    // ========================================
    // 27. MAIN METHOD
    // ========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TaskAssignmentGUI window =
                new TaskAssignmentGUI();

            window.setVisible(true);
        });
    }
}
