package hms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardScreen extends BaseScreen {
    private static final int TOTAL_BEDS = 50;

    private final JPanel statCards = new JPanel(new GridLayout(1, 4, 16, 0));
    private final DefaultTableModel appointmentModel = new DefaultTableModel(
            new String[]{"Patient Name", "Doctor", "Date & Time", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DashboardScreen() {
        super("Dashboard");
        statCards.setOpaque(false);

        JTable table = new JTable(appointmentModel);
        table.setRowHeight(26);
        setAccessible(table, "Recent appointments", "Latest appointments and their status");

        JLabel recent = new JLabel("Recent Appointments");
        recent.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(recent, BorderLayout.NORTH);
        bottom.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(statCards, BorderLayout.NORTH);
        body.add(bottom, BorderLayout.CENTER);
        setBody(body);
    }

    @Override
    public void refresh() {
        statCards.removeAll();
        statCards.add(statCard("Total Patients", String.valueOf(DataStore.getPatients().size()),
                new Color(0xE3F2FD)));
        statCards.add(statCard("Total Doctors", String.valueOf(DataStore.getDoctors().size()),
                new Color(0xE0F7F4)));
        statCards.add(statCard("Appointments", String.valueOf(DataStore.getAppointments().size()),
                new Color(0xEDE7F6)));
        statCards.add(statCard("Total Beds", String.valueOf(TOTAL_BEDS), new Color(0xFFF8E1)));
        statCards.revalidate();
        statCards.repaint();

        appointmentModel.setRowCount(0);
        for (String[] a : DataStore.getAppointments()) {
            appointmentModel.addRow(new Object[]{a[0], a[1], a[2], a[3]});
        }
    }

    private static JPanel statCard(String title, String value, Color background) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(background);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 26));

        card.add(t);
        card.add(v);
        setAccessible(card, title, title + ": " + value);
        return card;
    }
}