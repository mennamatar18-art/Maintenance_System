package gui;

import managers.ReportManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/** Reports screen embedded in MainWindow. */
public class ReportGUI extends JPanel {
    private final ReportManager manager;
    private final JComboBox<String> reportBox = new JComboBox<>();
    private final JTextField fromField = new JTextField(10), toField = new JTextField(10);
    private final JComboBox<String> typeBox = new JComboBox<>(), statusBox = new JComboBox<>(), techBox = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table = new JTable(model);
    private final JTextArea stats = new JTextArea(5,30);

    public ReportGUI(ReportManager manager) {
        this.manager=manager;
        setLayout(new BorderLayout(10,10));
        setBackground(new Color(241,245,249));
        build();
    }

    private void build() {
        JPanel top=new JPanel(new GridLayout(0,1,6,6));
        top.setBackground(Color.WHITE);
        JLabel title=new JLabel("Reporting Module");
        title.setFont(new Font("Arial",Font.BOLD,22));
        title.setForeground(new Color(5,100,80));
        top.add(title);
        JPanel choose=new JPanel(new FlowLayout(FlowLayout.LEFT));
        choose.add(new JLabel("Report:")); choose.add(reportBox);
        choose.add(new JLabel("From yyyy-MM-dd:")); choose.add(fromField);
        choose.add(new JLabel("To:")); choose.add(toField);
        top.add(choose);
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Type:")); filters.add(typeBox);
        filters.add(new JLabel("Status:")); filters.add(statusBox);
        filters.add(new JLabel("Technician:")); filters.add(techBox);
        JButton generate=new JButton("Generate Report");
        JButton clear=new JButton("Clear Filters");
        JButton export=new JButton("Export CSV");
        filters.add(generate); filters.add(clear); filters.add(export);
        top.add(filters);
        add(top,BorderLayout.NORTH);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table),BorderLayout.CENTER);
        stats.setEditable(false);
        stats.setLineWrap(true);
        stats.setBorder(BorderFactory.createTitledBorder("Statistics"));
        add(new JScrollPane(stats),BorderLayout.SOUTH);

        fill(typeBox,manager.getTypes());
        fill(statusBox,manager.getStatuses());
        fill(techBox,manager.getTechnicians());
        for(String r:manager.getAvailableReports()) reportBox.addItem(r);
        generate.addActionListener(e->generate());
        clear.addActionListener(e->{fromField.setText("");toField.setText("");typeBox.setSelectedIndex(0);statusBox.setSelectedIndex(0);techBox.setSelectedIndex(0);generate();});
        export.addActionListener(e->export());
        if(reportBox.getItemCount()>0) generate();
    }
    private void fill(JComboBox<String> box,List<String> values){box.addItem("All");for(String v:values)box.addItem(v);}
    private void generate(){
        try{
            LocalDate from=parse(fromField.getText()),to=parse(toField.getText());
            if(from!=null&&to!=null&&from.isAfter(to))throw new IllegalArgumentException("From date must be before To date.");
            String report=(String)reportBox.getSelectedItem();
            if(report==null)return;
            List<String[]> rows=manager.generate(report,from,to,(String)typeBox.getSelectedItem(),
                    (String)statusBox.getSelectedItem(),(String)techBox.getSelectedItem());
            model.setDataVector(rows.toArray(new Object[0][]),manager.getColumns(report));
            stats.setText(manager.statistics(report,rows));
        }catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Report Error",JOptionPane.ERROR_MESSAGE);}
    }
    private LocalDate parse(String value){
        String v=value.trim(); if(v.isEmpty())return null;
        return LocalDate.parse(v);
    }
    private void export(){
        if(model.getRowCount()==0){JOptionPane.showMessageDialog(this,"Generate a report first.");return;}
        JFileChooser chooser=new JFileChooser();
        chooser.setSelectedFile(new File("report.csv"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        try(java.io.PrintWriter out=new java.io.PrintWriter(chooser.getSelectedFile(),"UTF-8")){
            for(int c=0;c<model.getColumnCount();c++){if(c>0)out.print(",");out.print(csv(model.getColumnName(c)));}out.println();
            for(int r=0;r<model.getRowCount();r++){for(int c=0;c<model.getColumnCount();c++){if(c>0)out.print(",");out.print(csv(String.valueOf(model.getValueAt(r,c))));}out.println();}
            JOptionPane.showMessageDialog(this,"Report exported successfully.");
        }catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Export Error",JOptionPane.ERROR_MESSAGE);}
    }
    private String csv(String s){return "\""+s.replace("\"","\"\"")+"\"";}
}


