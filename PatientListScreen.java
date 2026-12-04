package hms;

import javax.swing.*;
import java.util.List;

public class PatientListScreen extends TableScreen {
    private final MainFrame frame;

    public PatientListScreen(MainFrame frame) {
        super("Patients",
                new String[]{"ID", "Name", "Gender", "Age", "Phone"},
                "Search by name, ID or phone...",
                "Add Patient");
        this.frame = frame;
        refresh();
    }

    @Override
    protected List<Object[]> loadRows() {
        return DataStore.getPatients().stream()
                .map(p -> new Object[]{p.getId(), p.getName(), p.getGender(), p.getAge(), p.getPhone()})
                .toList();
    }

    @Override
    protected void onAdd() {
        frame.showScreen("Register");     // navigate to the registration form
    }

    @Override
    protected void onRowActivated(int modelRow) {   // double-click
        Patient p = DataStore.getPatients().get(modelRow);
        JOptionPane.showMessageDialog(this,
                "ID: " + p.getId()
                        + "\nName: " + p.getName()
                        + "\nGender: " + p.getGender()
                        + "\nAge: " + p.getAge()
                        + "\nPhone: " + p.getPhone()
                        + "\nAddress: " + p.getAddress()
                        + "\nBlood group: " + p.getBloodGroup(),
                "Patient details", JOptionPane.INFORMATION_MESSAGE);
    }
}