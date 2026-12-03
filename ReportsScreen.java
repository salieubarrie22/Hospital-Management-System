package hms;

import javax.swing.*;
import java.awt.*;

public class ReportsScreen extends BaseScreen {
    private static final String[] REPORTS =
            {"Patient Report", "Appointment Report", "Doctor Report", "Revenue Report"};

    private final JToggleButton[] tiles = new JToggleButton[REPORTS.length];
    private final ButtonGroup group = new ButtonGroup();   // only one report selected at a time
    private final JTextField from = new JTextField(10);
    private final JTextField to = new JTextField(10);

    public ReportsScreen() {
        super("Reports");
        setBody(buildBody());
    }

    private JComponent buildBody() {
        JPanel tileGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        tileGrid.setOpaque(false);
        for (int i = 0; i < REPORTS.length; i++) {
            tiles[i] = new JToggleButton(REPORTS[i]);
            tiles[i].setFont(new Font("SansSerif", Font.BOLD, 15));
            setAccessible(tiles[i], REPORTS[i], "Select " + REPORTS[i]);
            group.add(tiles[i]);
            tileGrid.add(tiles[i]);
        }
        tiles[0].setSelected(true);

        JPanel dates = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dates.setOpaque(false);
        dates.add(labeled("From (yyyy-mm-dd)", from));
        dates.add(labeled("To (yyyy-mm-dd)", to));

        JButton generate = button("Generate Report", true, "Create the selected report (Alt+G)");
        generate.addActionListener(e -> generateReport());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(generate);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(dates, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(tileGrid, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        return body;
    }

    private void generateReport() {
        int index = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].isSelected()) index = i;
        }

        String text;
        switch (index) {
            case 0 -> text = "Total registered patients: " + DataStore.getPatients().size();
            case 1 -> {
                long confirmed = DataStore.getAppointments().stream()
                        .filter(a -> a[3].equals("Confirmed")).count();
                text = "Total appointments: " + DataStore.getAppointments().size()
                        + "\nConfirmed: " + confirmed;
            }
            case 2 -> {
                StringBuilder sb = new StringBuilder("Doctors on staff:\n");
                for (Person p : DataStore.getDoctors()) {       // polymorphic call: getRole()
                    sb.append("- ").append(p.getRole()).append(": ").append(p.getName()).append('\n');
                }
                text = sb.toString();
            }
            default -> text = "Consultations booked: " + DataStore.getAppointments().size()
                    + "\n(Fee tracking is not configured yet.)";
        }

        JOptionPane.showMessageDialog(this,
                text + "\nPeriod: " + from.getText() + " to " + to.getText(),
                REPORTS[index], JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        // reports are generated on demand, so nothing to reload here
    }
}