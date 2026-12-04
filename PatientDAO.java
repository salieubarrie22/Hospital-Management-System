package hms;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO = Data Access Object. All SQL for patients lives here. */
public class PatientDAO {

    public void insert(Patient p) throws SQLException {
        String sql = "INSERT INTO patients (id, name, gender, age, phone, address, blood_group) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {   // ? placeholders prevent SQL injection
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getGender());
            ps.setInt(4, p.getAge());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getBloodGroup());
            ps.executeUpdate();
        }   // try-with-resources closes the connection automatically
    }

    public List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY id";
        try (Connection con = DBConnection.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Patient(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("blood_group")));
            }
        }
        return list;
    }
}