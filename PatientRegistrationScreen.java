package hms;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PatientRegistrationScreen extends BaseScreen {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MainFrame frame;
    private final JTextField fullName = new JTextField();
    private final JTextField dob = new JTextField();
    private final JComboBox<String> gender = new JComboBox<>(new String[]{"Select gender", "Male", "Female"});
    private final JTextField phone = new JTextField();
    private final JTextField address = new JTextField();
    private final JComboBox<String> bloodGroup = new JComboBox<>(
            new String[]{"Select blood group", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});

    public PatientRegistrationScreen(MainFrame frame) {
        super("Register New Patient");
        this.frame = frame;
        setBody(buildForm());
    }

    private JComponent buildForm() {
        dob.setToolTipText("Format: dd/mm/yyyy");

        JPanel fields = new JPanel(new GridLayout(0, 2, 20, 16));   // GridLayout: two columns
        fields.setOpaque(false);
        fields.add(labeled("Full Name *", fullName));
        fields.add(labeled("Date of Birth * (dd/mm/yyyy)", dob));
        fields.add(labeled("Gender *", gender));
        fields.add(labeled("Phone Number *", phone));
        fields.add(labeled("Address", address));
        fields.add(labeled("Blood Group", bloodGroup));

        JButton reset = button("Reset", false, "Clear the form");
        JButton save = button("Save", true, "Save the new patient (Alt+S)");
        reset.addActionListener(e -> clearForm());
        save.addActionListener(e -> savePatient());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));   // FlowLayout
        buttons.setOpaque(false);
        buttons.add(reset);
        buttons.add(save);

        JPanel wrapper = new JPanel(new BorderLayout(0, 24));
        wrapper.setOpaque(false);
        wrapper.add(fields, BorderLayout.NORTH);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    private void savePatient() {
        String name = fullName.getText().trim();
        String phoneNo = phone.getText().trim();
        if (name.isEmpty() || phoneNo.isEmpty() || gender.getSelectedIndex() == 0) {
            warn(this, "Please fill in all required fields (*).");
            return;
        }

        int age;
        try {
            LocalDate birth = LocalDate.parse(dob.getText().trim(), DATE_FORMAT);
            age = Period.between(birth, LocalDate.now()).getYears();
        } catch (DateTimeParseException ex) {
            warn(this, "Date of birth must be in the format dd/mm/yyyy.");
            return;
        }

        String blood = bloodGroup.getSelectedIndex() == 0 ? "N/A" : bloodGroup.getSelectedItem().toString();
        Patient p = new Patient(DataStore.nextPatientId(), name,
                gender.getSelectedItem().toString(), age, phoneNo, address.getText().trim(), blood);

        try {
            DataStore.addPatient(p);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not save to database:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Patient saved with ID " + p.getId() + ".",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        frame.showScreen("Patients");
    }

    private void clearForm() {
        fullName.setText("");
        dob.setText("");
        phone.setText("");
        address.setText("");
        gender.setSelectedIndex(0);
        bloodGroup.setSelectedIndex(0);
    }

    @Override
    public void refresh() {
        // nothing to reload: the form is always ready for a new patient
    }
}