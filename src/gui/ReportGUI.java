package gui;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.TreeSet;

/** Reporting window. Run this class to start the Reporting Module on its own. */
public class ReportGUI extends JFrame {
    private static final String ALL = "All";

    private final ReportManager manager;
    private final JComboBox<String> reportCombo = new JComboBox<>();
    private final JTextField fromField = new JTextField(8);
    private final JTextField toField = new JTextField(8);
    private final JComboBox<String> typeCombo = new JComboBox<>();
    private final JComboBox<String> statusCombo = new JComboBox<>();
    private final JComboBox<String> technicianCombo = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextArea statsArea = new JTextArea(5, 40);
    private final JLabel infoLabel = new JLabel(" ");
    private String lastGenerated = null;

    public ReportGUI(ReportManager manager) {
        super("Reporting Module - Maintenance and Service Request System");
        this.manager = manager;
        fillCombos();
        buildLayout();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    private void fillCombos() {
        for (String name : manager.getAvailableReports()) {
            reportCombo.addItem(name);
        }

        typeCombo.addItem(ALL);
        TreeSet<String> types = new TreeSet<>();
        for (Request r : manager.getDataStore().getRequests()) {
            types.add(r.getType());
        }
        for (String t : types) {
            typeCombo.addItem(t);
        }

        statusCombo.addItem(ALL);
        for (String s : Status.ALL) {
            statusCombo.addItem(s);
        }

        technicianCombo.addItem(ALL);
        TreeSet<String> technicians = new TreeSet<>();
        for (Task t : manager.getDataStore().getTasks()) {
            technicians.add(t.getTechnician());
        }
        for (String t : technicians) {
            technicianCombo.addItem(t);
        }
    }

    private void buildLayout() {
        fromField.setToolTipText("yyyy-MM-dd");
        toField.setToolTipText("yyyy-MM-dd");

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Logged in as: " + manager.getRole()));
        row1.add(new JLabel("   Report:"));
        row1.add(reportCombo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("From (yyyy-MM-dd):"));
        row2.add(fromField);
        row2.add(new JLabel("To:"));
        row2.add(toField);
        row2.add(new JLabel("Type:"));
        row2.add(typeCombo);
        row2.add(new JLabel("Status:"));
        row2.add(statusCombo);
        row2.add(new JLabel("Technician:"));
        row2.add(technicianCombo);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton generateButton = new JButton("Generate Report");
        JButton clearButton = new JButton("Clear Filters");
        JButton saveButton = new JButton("Save to File");
        row3.add(generateButton);
        row3.add(clearButton);
        row3.add(saveButton);
        row3.add(new JLabel("(Status filter works for the Request Report only)"));

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(row1);
        top.add(row2);
        top.add(row3);

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

        statsArea.setEditable(false);
        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setBorder(BorderFactory.createTitledBorder("Statistics"));
        statsScroll.setPreferredSize(new Dimension(100, 130));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(infoLabel, BorderLayout.NORTH);
        bottom.add(statsScroll, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> generate());
        clearButton.addActionListener(e -> clearFilters());
        saveButton.addActionListener(e -> save());
    }

    /** Reads the filter fields. Returns null (after showing a message) if a date is invalid. */
    private ReportFilter buildFilter() {
        ReportFilter filter = new ReportFilter();
        try {
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            if (!from.isEmpty()) {
                filter.setFromDate(LocalDate.parse(from));
            }
            if (!to.isEmpty()) {
                filter.setToDate(LocalDate.parse(to));
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter dates as yyyy-MM-dd (example: 2026-11-30).",
                    "Invalid date", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (filter.getFromDate() != null && filter.getToDate() != null
                && filter.getFromDate().isAfter(filter.getToDate())) {
            JOptionPane.showMessageDialog(this, "The 'From' date must be before the 'To' date.",
                    "Invalid date range", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        filter.setType(valueOf(typeCombo));
        filter.setStatus(valueOf(statusCombo));
        filter.setTechnician(valueOf(technicianCombo));
        return filter;
    }

    private static String valueOf(JComboBox<String> combo) {
        String value = (String) combo.getSelectedItem();
        return (value == null || value.equals(ALL)) ? null : value;
    }

    private void generate() {
        String name = (String) reportCombo.getSelectedItem();
        if (name == null) {
            JOptionPane.showMessageDialog(this, "No reports are available for your role.");
            return;
        }
        ReportFilter filter = buildFilter();
        if (filter == null) {
            return;
        }
        try {
            List<String[]> rows = manager.filterReport(name, filter);
            tableModel.setColumnIdentifiers(manager.getColumns(name));
            tableModel.setRowCount(0);
            for (String[] row : rows) {
                tableModel.addRow(row);
            }
            statsArea.setText(manager.calculateStatistics(name));
            infoLabel.setText("  " + name + ": " + rows.size() + " row(s)");
            lastGenerated = name;
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Access denied", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFilters() {
        fromField.setText("");
        toField.setText("");
        typeCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        technicianCombo.setSelectedIndex(0);
    }

    private void save() {
        if (lastGenerated == null) {
            JOptionPane.showMessageDialog(this, "Please generate a report first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(lastGenerated.replace(" ", "_") + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            manager.saveToFile(lastGenerated, chooser.getSelectedFile().getPath());
            JOptionPane.showMessageDialog(this, "Report saved successfully.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // In the full system the role comes from the Login module. Here we just ask for it.
            String[] roles = {"Admin", "Supervisor"};
            String role = (String) JOptionPane.showInputDialog(null, "Login as:", "Select Role",
                    JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
            if (role == null) {
                return;
            }
            try {
                DataStore data = new DataStore();
                data.load("data");
                new ReportGUI(new ReportManager(data, role)).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load the data files from the 'data' folder:\n"
                        + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
