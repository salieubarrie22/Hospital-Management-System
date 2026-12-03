package hms;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Holds all application data. Patients are saved to PostgreSQL; the rest is in memory. */
public final class DataStore {
    private static final PatientDAO patientDAO = new PatientDAO();
    private static final List<Patient> patients = new ArrayList<>();
    private static final List<Doctor> doctors = new ArrayList<>();
    private static final List<String[]> appointments = new ArrayList<>(); // patient, doctor, date+time, status, reason
    private static final List<String[]> records = new ArrayList<>();      // date, patient, doctor, diagnosis
    private static final List<String[]> users = new ArrayList<>();        // id, name, role, username, password
    private static boolean databaseOnline = false;

    static {                       // runs once, when the class is first used
        seedSampleData();
        try {
            List<Patient> stored = patientDAO.findAll();
            if (!stored.isEmpty()) {
                patients.clear();
                patients.addAll(stored);
            }
            databaseOnline = true;
        } catch (SQLException e) {
            System.err.println("PostgreSQL not reachable, using sample data: " + e.getMessage());
        }
    }

    private static void seedSampleData() {
        patients.add(new Patient("P001", "John Kamara", "Male", 28, "0761234567", "N/A", "O+"));
        patients.add(new Patient("P002", "Fatmata Conteh", "Female", 32, "0779876543", "N/A", "A+"));
        patients.add(new Patient("P003", "Alhaji Bangura", "Male", 45, "0785551212", "N/A", "B+"));
        patients.add(new Patient("P004", "Mariama Dumbuya", "Female", 26, "0793344556", "N/A", "O-"));
        patients.add(new Patient("P005", "Ibrahim Sorie", "Male", 38, "0767788990", "N/A", "AB+"));

        doctors.add(new Doctor("D001", "Dr. A. Johnson", "General Medicine", "0761112233"));
        doctors.add(new Doctor("D002", "Dr. S. Williams", "Pediatrics", "0774445566"));
        doctors.add(new Doctor("D003", "Dr. M. Sillah", "Surgery", "0787778899"));
        doctors.add(new Doctor("D004", "Dr. R. Taylor", "Gynecology", "0790001122"));
        doctors.add(new Doctor("D005", "Dr. K. Bangura", "Cardiology", "0763344557"));

        appointments.add(new String[]{"John Kamara", "Dr. A. Johnson", "2025-06-16 09:00", "Confirmed", "Checkup"});
        appointments.add(new String[]{"Fatmata Conteh", "Dr. S. Williams", "2025-06-16 10:30", "Pending", "Fever"});
        appointments.add(new String[]{"Alhaji Bangura", "Dr. M. Sillah", "2025-06-16 11:00", "Confirmed", "Blood pressure"});
        appointments.add(new String[]{"Mariama Dumbuya", "Dr. R. Taylor", "2025-06-16 14:30", "Confirmed", "Pregnancy check"});

        records.add(new String[]{"2025-06-10", "John Kamara", "Dr. A. Johnson", "Flu"});
        records.add(new String[]{"2025-06-08", "Fatmata Conteh", "Dr. S. Williams", "Malaria"});
        records.add(new String[]{"2025-06-05", "Alhaji Bangura", "Dr. M. Sillah", "Hypertension"});
        records.add(new String[]{"2025-06-02", "Mariama Dumbuya", "Dr. R. Taylor", "Pregnancy Check"});
        records.add(new String[]{"2025-05-28", "Ibrahim Sorie", "Dr. K. Bangura", "Diabetes"});

        users.add(new String[]{"U001", "Admin User", "Admin", "admin", "admin123"});
        users.add(new String[]{"U002", "Dr. A. Johnson", "Doctor", "ajohnson", "doctor123"});
        users.add(new String[]{"U003", "Nurse Faith", "Nurse", "nfaith", "nurse123"});
        users.add(new String[]{"U004", "Receptionist", "Receptionist", "reception", "front123"});
    }

    // ----- getters -----
    public static List<Patient> getPatients()        { return patients; }
    public static List<Doctor> getDoctors()          { return doctors; }
    public static List<String[]> getAppointments()   { return appointments; }
    public static List<String[]> getRecords()        { return records; }
    public static List<String[]> getUsers()          { return users; }
    public static boolean isDatabaseOnline()         { return databaseOnline; }

    // ----- ID generators -----
    public static String nextPatientId() { return String.format("P%03d", patients.size() + 1); }
    public static String nextDoctorId()  { return String.format("D%03d", doctors.size() + 1); }
    public static String nextUserId()    { return String.format("U%03d", users.size() + 1); }

    // ----- writes -----
    public static void addPatient(Patient p) throws SQLException {
        if (databaseOnline) patientDAO.insert(p);   // save to PostgreSQL first
        patients.add(p);
    }
    public static void addDoctor(Doctor d)           { doctors.add(d); }
    public static void addAppointment(String[] row)  { appointments.add(row); }
    public static void addRecord(String[] row)       { records.add(row); }
    public static void addUser(String[] row)         { users.add(row); }

    /** Returns the user row if the credentials match, otherwise null. */
    public static String[] authenticate(String username, String password) {
        for (String[] u : users) {
            if (u[3].equalsIgnoreCase(username) && u[4].equals(password)) return u;
        }
        return null;
    }
}