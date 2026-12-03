package hms;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AppointmentScreen extends BaseScreen {
    private final JComboBox<String> patientBox = new JComboBox<>();
    private final JComboBox<String> doctorBox = new JComboBox<>();
    private final JTextField date = new JTextField();
    private final JComboBox<String> time = new JComboBox<>(
            new String[]{"Select time", "09:00", "10:00", "11:00", "12:00", "14:00", "15:00", "16:00"});
    private final JTextArea reason = new JTextArea(4, 20);

    public AppointmentScreen() {
        super("Book Appointment");
        setBody(buildForm());
    }

    private JComponent buildForm() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 20, 16));
        grid.setOpaque(false);
        grid.add(labeled("Patient *", patientBox));
        grid.add(labeled("Doctor *", doctorBox));
        grid.add(labeled("Date * (yyyy-mm-dd)", date));
        grid.add(labeled("Time *", time));

        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        JPanel reasonPanel = labeled("Reason / Symptoms", new JScrollPane(reason));

        JButton cancel = button("Cancel", false, "Clear the booking form");
        JButton book = button("Book", true, "Book this appointment (Alt+B)");
        cancel.addActionListener(e -> clearForm());
        book.addActionListener(e -> bookAppointment());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(book);

        JPanel wrapper = new JPanel(new BorderLayout(0, 20));
        wrapper.setOpaque(false);
        wrapper.add(grid, BorderLayout.NORTH);
        wrapper.add(reasonPanel, BorderLayout.CENTER);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    private void bookAppointment() {
        if (patientBox.getSelectedItem() == null || doctorBox.getSelectedItem() == null
                || time.getSelectedIndex() == 0) {
            warn(this, "Please select a patient, a doctor and a time.");
            return;
        }
        try {
            LocalDate.parse(date.getText().trim());
        } catch (DateTimeParseException ex) {
            warn(this, "Date must be in the format yyyy-mm-dd.");
            return;
        }

        DataStore.addAppointment(new String[]{
                patientBox.getSelectedItem().toString(),
                doctorBox.getSelectedItem().toString(),
                date.getText().trim() + " " + time.getSelectedItem(),
                "Pending",
                reason.getText().trim()});
        JOptionPane.showMessageDialog(this, "Appointment booked.", "Success",
                JOptionPane.INFORMATION_MESSAGE);
        clearForm();
    }

    private void clearForm() {
        date.setText("");
        time.setSelectedIndex(0);
        reason.setText("");
    }

    @Override
    public void refresh() {
        patientBox.removeAllItems();
        for (Patient p : DataStore.getPatients()) patientBox.addItem(p.getName());
        doctorBox.removeAllItems();
        for (Doctor d : DataStore.getDoctors()) doctorBox.addItem(d.getName());
    }
}