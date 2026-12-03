package hms;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout rootCards = new CardLayout();   // switches between login and app
    private final JPanel root = new JPanel(rootCards);

    private final CardLayout screenCards = new CardLayout(); // switches between screens
    private final JPanel screens = new JPanel(screenCards);

    private final Map<String, BaseScreen> screenMap = new LinkedHashMap<>();
    private final Map<String, JToggleButton> menuItems = new LinkedHashMap<>();
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));   // GridLayout: equal-height rows
    private final JLabel userLabel = new JLabel();

    public MainFrame() {
        super("Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        root.add(new LoginScreen(this), "login");
        root.add(buildShell(), "app");
        setContentPane(root);
        rootCards.show(root, "login");
    }

    private JPanel buildShell() {
        register("Dashboard", new DashboardScreen());
        register("Patients", new PatientListScreen(this));
        register("Register", new PatientRegistrationScreen(this));   // reached from the Patients screen
        register("Doctors", new DoctorScreen());
        register("Appointments", new AppointmentScreen());
        register("Medical Records", new MedicalRecordsScreen());
        register("Users", new UserManagementScreen());
        register("Reports", new ReportsScreen());

        JPanel shell = new JPanel(new BorderLayout());
        shell.add(buildHeader(), BorderLayout.NORTH);
        shell.add(buildSidebar(), BorderLayout.WEST);
        shell.add(screens, BorderLayout.CENTER);
        return shell;
    }

    private void register(String key, BaseScreen screen) {
        screenMap.put(key, screen);
        screens.add(screen, key);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BaseScreen.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Hospital Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        userLabel.setForeground(Color.WHITE);
        JButton logout = BaseScreen.button("Logout", false, "Sign out (Alt+L)");
        logout.addActionListener(e -> showLogin());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(userLabel);
        right.add(logout);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Color.WHITE);
        side.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        menu.setOpaque(false);
        ButtonGroup group = new ButtonGroup();   // only one menu item selected at a time

        String[] items = {"Dashboard", "Patients", "Doctors", "Appointments",
                "Medical Records", "Users", "Reports"};
        for (String key : items) {
            JToggleButton b = new JToggleButton(key);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setOpaque(true);
            b.setBackground(Color.WHITE);
            b.setToolTipText("Open " + key);
            BaseScreen.setAccessible(b, key + " menu", "Go to " + key);

            // ItemListener: change colour when the menu item is selected
            b.addItemListener(ev -> {
                boolean on = b.isSelected();
                b.setBackground(on ? BaseScreen.PRIMARY : Color.WHITE);
                b.setForeground(on ? Color.WHITE : Color.DARK_GRAY);
            });
            // ActionListener: open the screen
            b.addActionListener(e -> showScreen(key));

            group.add(b);
            menuItems.put(key, b);
            menu.add(b);
            if (key.equals("Dashboard")) b.setSelected(true);
        }
        side.add(menu, BorderLayout.NORTH);
        return side;
    }

    /** Shows only the menu items the signed-in user may use. */
    private void refreshMenu() {
        menu.removeAll();
        for (Map.Entry<String, JToggleButton> entry : menuItems.entrySet()) {
            boolean adminOnly = entry.getKey().equals("Users");
            if (!adminOnly || Session.isAdmin()) menu.add(entry.getValue());
        }
        menu.revalidate();
        menu.repaint();
    }

    // ----- navigation -----
    public void showScreen(String key) {
        if (key.equals("Users") && !Session.isAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "Only the administrator can manage users.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        screenCards.show(screens, key);
        screenMap.get(key).refresh();
    }

    public void showApp(String userName) {
        userLabel.setText("Signed in: " + userName + " (" + Session.getRole() + ")");
        refreshMenu();
        showScreen("Dashboard");
        rootCards.show(root, "app");
    }

    public void showLogin() {
        Session.end();
        rootCards.show(root, "login");
    }
}