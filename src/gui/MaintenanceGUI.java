
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

import models.MaintenanceRequest;
import models.RequestHistoryEntry;
import managers.RequestManager;
import managers.TaskManager;
import models.RequestType;

public class MaintenanceGUI extends JPanel {

    private RequestManager manager;
    private TaskManager taskManager;

    private JTextField userField = new JTextField();
    private JTextField titleField = new JTextField();
    private JTextField descField = new JTextField();
    private JTextField locationField = new JTextField();

    private JComboBox<RequestType> typeBox = new JComboBox<>();
    private JTextField searchField = new JTextField(12);

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Title", "Type", "Location", "Status", "Date"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(model);
    private JTextArea historyArea = new JTextArea(5, 30);

    private final Color BG = new Color(245, 247, 250);
    private final Color BLUE = new Color(36, 110, 180);
    private final Color TEXT = new Color(36, 54, 75);
    private final Color BORDER = new Color(230, 235, 242);

    public MaintenanceGUI(
            RequestManager manager,
            List<RequestType> types,
            String currentUserId,
            TaskManager taskManager
    ) {

        this.manager = manager;
        this.taskManager = taskManager;

        setLayout(new BorderLayout(10, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // User ID
        userField.setText(currentUserId);
        userField.setEditable(false);
        styleField(userField);

        // Request Types
        if (types != null) {
            for (RequestType t : types) {
                typeBox.addItem(t);
            }
        }

        styleField(titleField);
        styleField(descField);
        styleField(locationField);
        styleField(searchField);

        typeBox.setFont(new Font("Arial", Font.PLAIN, 13));

        // Table
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(215, 230, 245));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setBackground(new Color(230, 235, 242));
        header.setForeground(TEXT);
        header.setPreferredSize(new Dimension(0, 32));

        // History
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setFont(new Font("Arial", Font.PLAIN, 13));
        historyArea.setBackground(Color.WHITE);
        historyArea.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        // Form
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 12));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        form.setBackground(Color.WHITE);

        addFormRow(form, "User ID:", userField);
        addFormRow(form, "Title:", titleField);
        addFormRow(form, "Description:", descField);
        addFormRow(form, "Location:", locationField);
        addFormRow(form, "Type:", typeBox);

        JButton createBtn = createButton("Create");
        JButton modifyBtn = createButton("Modify");
        JButton cancelBtn = createButton("Cancel Request");
        JButton myBtn = createButton("My Requests");

        form.add(createBtn);
        form.add(modifyBtn);
        form.add(cancelBtn);
        form.add(myBtn);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(Color.WHITE);
        left.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createTitledBorder("Request Information")
                )
        );
        left.add(form, BorderLayout.NORTH);
        left.setPreferredSize(new Dimension(330, 0));

        // Search
        JButton searchBtn = createButton("Search");

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        search.setBackground(Color.WHITE);

        JLabel keywordLabel = new JLabel("Keyword:");
        keywordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        keywordLabel.setForeground(TEXT);

        search.add(keywordLabel);
        search.add(searchField);
        search.add(searchBtn);

        // Table Panel
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBackground(BG);
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        // History Panel
        JScrollPane historyPane = new JScrollPane(historyArea);
        historyPane.setBorder(
                BorderFactory.createTitledBorder("Request History")
        );
        historyPane.setPreferredSize(new Dimension(0, 130));

        // Content
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(BG);

        content.add(left, BorderLayout.WEST);
        content.add(center, BorderLayout.CENTER);
        content.add(historyPane, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        // Actions
        createBtn.addActionListener(e -> createRequest());
        modifyBtn.addActionListener(e -> modifyRequest());
        cancelBtn.addActionListener(e -> cancelRequest());

        myBtn.addActionListener(e ->
                fillTable(manager.getRequestsByUser(userField.getText()))
        );

        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });

        refresh();
    }

    private void addFormRow(
            JPanel panel,
            String labelText,
            JComponent component
    ) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(TEXT);

        panel.add(label);
        panel.add(component);
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(150, 30));
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        return button;
    }

    private void createRequest() {

        try {

            manager.createRequest(
                    userField.getText(),
                    titleField.getText(),
                    descField.getText(),
                    locationField.getText(),
                    (RequestType) typeBox.getSelectedItem()
            );

            titleField.setText("");
            descField.setText("");
            locationField.setText("");

            refresh();

            JOptionPane.showMessageDialog(
                    this,
                    "Request created successfully!"
            );

        } catch (Exception ex) {
            error(ex);
        }
    }

    private void modifyRequest() {

        try {

            manager.modifyRequest(
                    selectedCode(),
                    titleField.getText(),
                    descField.getText(),
                    locationField.getText(),
                    (RequestType) typeBox.getSelectedItem()
            );

            refresh();

            JOptionPane.showMessageDialog(
                    this,
                    "Request updated successfully!"
            );

        } catch (Exception ex) {
            error(ex);
        }
    }

    private void cancelRequest() {

        try {

            String code = selectedCode();

            // Cancel the request
            manager.cancelRequest(code);

            // Cancel its task assignment if it exists
            if (taskManager != null) {
                taskManager.cancelAssignmentForRequest(code);
            }

            refresh();

            JOptionPane.showMessageDialog(
                    this,
                    "Request canceled successfully!"
            );

        } catch (Exception ex) {
            error(ex);
        }
    }

    private void refresh() {

        fillTable(manager.searchRequests(searchField.getText()));
    }

    private void fillTable(List<MaintenanceRequest> list) {

        model.setRowCount(0);
        historyArea.setText("");

        for (MaintenanceRequest r : list) {

            model.addRow(new Object[]{
                    r.getCode(),
                    r.getTitle(),
                    r.getType(),
                    r.getLocation(),
                    r.getStatus(),
                    r.getCreationDate()
            });
        }
    }

    private void showSelected() {

        if (table.getSelectedRow() < 0) {
            return;
        }

        try {

            MaintenanceRequest r = manager.getRequest(selectedCode());

            titleField.setText(r.getTitle());
            descField.setText(r.getDescription());
            locationField.setText(r.getLocation());

            selectRequestType(r.getType());

            // Retrieves the saved history records for the selected request.
            List<RequestHistoryEntry> history =
                manager.getRequestHistory(r.getCode());

            // Displays all recorded events in the history area.
            StringBuilder historyText = new StringBuilder();

            for (RequestHistoryEntry entry : history) {
                historyText.append(entry.toString())
                    .append(System.lineSeparator());
            }

            historyArea.setText(historyText.toString());
            

        } catch (Exception ex) {
            error(ex);
        }
    }

    // Selects the matching request type using its unique ID.
private void selectRequestType(RequestType requestType) {

    if (requestType == null) {
        typeBox.setSelectedIndex(-1);
        return;
    }

    for (int i = 0; i < typeBox.getItemCount(); i++) {

        RequestType item = typeBox.getItemAt(i);

        if (item != null
                && item.getId() == requestType.getId()) {

            typeBox.setSelectedIndex(i);
            return;
        }
    }

    typeBox.setSelectedIndex(-1);
}

    private String selectedCode() {

        int row = table.getSelectedRow();

        if (row < 0) {
            throw new IllegalArgumentException(
                    "Select a request from the table first"
            );
        }

        return (String) model.getValueAt(row, 0);
    }

    private void error(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Standalone testing
    public static void main(String[] args) {

        RequestManager manager = new RequestManager();

        List<RequestType> types = List.of(
                new RequestType(1, "Electrical"),
                new RequestType(2, "Plumbing"),
                new RequestType(3, "Computer Maintenance")
        );

        if (manager.getAllRequests().isEmpty()) {

            manager.createRequest(
                    "emp01",
                    "Broken light",
                    "Hallway light not working",
                    "Building A",
                    types.get(0)
            );
        }

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Maintenance Request Management");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setContentPane(
                    new MaintenanceGUI(manager, types, "emp01", null)
            );

            frame.setSize(1040, 640);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }
}
