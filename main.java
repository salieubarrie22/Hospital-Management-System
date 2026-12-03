package hms;

import javax.swing.*;

public class main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        // Swing components must be created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
