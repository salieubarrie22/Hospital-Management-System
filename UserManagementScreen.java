package hms;

import javax.swing.*;
import java.util.List;

public class UserManagementScreen extends TableScreen {

    public UserManagementScreen() {
        super("Users",
                new String[]{"ID", "Name", "Role", "Username"},
                "Search by name, role or username...",
                "Add User");
        refresh();
    }

    @Override
    protected List<Object[]> loadRows() {
        // Password (index 4) is deliberately NOT shown in the table
        return DataStore.getUsers().stream()
                .map(u -> new Object[]{u[0], u[1], u[2], u[3]})
                .toList();
    }

    @Override
    protected void onAdd() {
        // Only the administrator may create accounts
        if (!Session.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "Only the administrator can add users.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] v = askFields(this, "Add User", "Full Name", "Role", "Username", "Password");
        if (v != null && !v[0].isEmpty() && !v[3].isEmpty()) {
            DataStore.addUser(new String[]{DataStore.nextUserId(), v[0], v[1], v[2], v[3]});
            refresh();
        }
    }
}