package hms;

import java.time.LocalDate;
import java.util.List;

public class MedicalRecordsScreen extends TableScreen {

    public MedicalRecordsScreen() {
        super("Medical Records",
                new String[]{"Date", "Patient Name", "Doctor", "Diagnosis"},
                "Search by patient name or diagnosis...",
                "Add Record");
        refresh();
    }

    @Override
    protected List<Object[]> loadRows() {
        return DataStore.getRecords().stream()
                .map(r -> (Object[]) r)
                .toList();
    }

    @Override
    protected void onAdd() {
        String[] v = askFields(this, "Add Medical Record", "Patient Name", "Doctor", "Diagnosis");
        if (v != null && !v[0].isEmpty()) {
            DataStore.addRecord(new String[]{LocalDate.now().toString(), v[0], v[1], v[2]});
            refresh();
        }
    }
}