
package gui;




import gui.LoginFrame;
import javax.swing.SwingUtilities;

public class MaintenanceSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
