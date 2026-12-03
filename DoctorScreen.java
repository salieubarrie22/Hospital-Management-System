package hms;

import java.util.List;

public class DoctorScreen extends TableScreen {

    public DoctorScreen() {
        super("Doctors",
                new String[]{"ID", "Name", "Specialization", "Phone"},
                "Search by name or specialization...",
                "Add Doctor");
        refresh();
    }

    @Override
    protected List<Object[]> loadRows() {
        return DataStore.getDoctors().stream()
                .map(d -> new Object[]{d.getId(), d.getName(), d.getSpecialization(), d.getPhone()})
                .toList();
    }

    @Override
    protected void onAdd() {
        String[] v = askFields(this, "Add Doctor", "Full Name", "Specialization", "Phone");
        if (v != null && !v[0].isEmpty()) {
            DataStore.addDoctor(new Doctor(DataStore.nextDoctorId(), v[0], v[1], v[2]));
            refresh();
        }
    }
}