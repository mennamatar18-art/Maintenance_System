package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import models.MaintenanceRequest;
import managers.RequestManager;
import models.RequestType;

public class MaintenanceGUI extends JFrame {
    private RequestManager manager;

    private JTextField userField = new JTextField("emp01");
    private JTextField titleField = new JTextField();
    private JTextField descField = new JTextField();
    private JTextField locationField = new JTextField();
    private JComboBox<RequestType> typeBox = new JComboBox<>();
    private JTextField searchField = new JTextField(12);

    private DefaultTableModel model = new DefaultTableModel(
            new String[] { "Code", "Title", "Type", "Location", "Status", "Date" }, 0);
    private JTable table = new JTable(model);
    private JTextArea historyArea = new JTextArea(5, 30);

    public MaintenanceGUI(RequestManager manager, List<RequestType> types) {
        super("Maintenance Request Management");
        this.manager = manager;
        for (RequestType t : types)
            typeBox.addItem(t);
        table.setDefaultEditor(Object.class, null); // table is read-only
        historyArea.setEditable(false);

        // Form (left)
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("User ID:"));
        form.add(userField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);

        JButton createBtn = new JButton("Create");
        JButton modifyBtn = new JButton("Modify");
        JButton cancelBtn = new JButton("Cancel Request");
        JButton myBtn = new JButton("My Requests");
        form.add(createBtn);
        form.add(modifyBtn);
        form.add(cancelBtn);
        form.add(myBtn);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        left.add(form, BorderLayout.NORTH);

        // Search (top of center)
        JButton searchBtn = new JButton("Search");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Keyword:"));
        search.add(searchField);
        search.add(searchBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        // History (bottom)
        JScrollPane historyPane = new JScrollPane(historyArea);
        historyPane.setBorder(BorderFactory.createTitledBorder("Request history"));

        add(left, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        add(historyPane, BorderLayout.SOUTH);

        // Actions
        createBtn.addActionListener(e -> createRequest());
        modifyBtn.addActionListener(e -> modifyRequest());
        cancelBtn.addActionListener(e -> cancelRequest());
        myBtn.addActionListener(e -> fillTable(manager.getRequestsByUser(userField.getText())));
        searchBtn.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                showSelected();
        });

        refresh();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 550);
        setLocationRelativeTo(null);
    }

    private void createRequest() {
        try {
            manager.createRequest(userField.getText(), titleField.getText(), descField.getText(),
                    locationField.getText(), (RequestType) typeBox.getSelectedItem());
            titleField.setText("");
            descField.setText("");
            locationField.setText("");
            refresh();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void modifyRequest() {
        try {
            manager.modifyRequest(selectedCode(), titleField.getText(), descField.getText(),
                    locationField.getText(), (RequestType) typeBox.getSelectedItem());
            refresh();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void cancelRequest() {
        try {
            manager.cancelRequest(selectedCode());
            refresh();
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
            model.addRow(new Object[] { r.getCode(), r.getTitle(), r.getType(),
                    r.getLocation(), r.getStatus(), r.getCreationDate() });
        }
    }

    // When a row is selected: fill the form and show its history
    private void showSelected() {
        if (table.getSelectedRow() < 0)
            return;
        MaintenanceRequest r = manager.getRequest(selectedCode());
        titleField.setText(r.getTitle());
        descField.setText(r.getDescription());
        locationField.setText(r.getLocation());
        typeBox.setSelectedItem(r.getType());
        historyArea.setText(String.join("\n", r.getHistory()));
    }

    private String selectedCode() {
        int row = table.getSelectedRow();
        if (row < 0)
            throw new IllegalArgumentException("Select a request from the table first");
        return (String) model.getValueAt(row, 0);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        RequestManager manager = new RequestManager();
        List<RequestType> types = List.of(
                new RequestType(1, "Electrical"),
                new RequestType(2, "Plumbing"),
                new RequestType(3, "Computer Maintenance"));
        manager.createRequest("emp01", "Broken light", "Hallway light not working", "Building A", types.get(0));

        SwingUtilities.invokeLater(() -> new MaintenanceGUI(manager, types).setVisible(true));
    }
}