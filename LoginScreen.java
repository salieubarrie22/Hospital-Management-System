package hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginScreen extends JPanel {
    private final MainFrame frame;
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);

    public LoginScreen(MainFrame frame) {
        super(new GridLayout(1, 2));           // two equal columns: brand | form
        this.frame = frame;
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(BaseScreen.PRIMARY);
        JLabel title = new JLabel("<html><center>Hospital<br>Management<br>System</center></html>",
                SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        BaseScreen.setAccessible(title, "Hospital Management System", "Application name");
        brand.add(title, BorderLayout.CENTER);
        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());   // GridBagLayout: rows stacked with spacing
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 60, 8, 60);

        JLabel heading = new JLabel("Login");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(BaseScreen.PRIMARY);

        BaseScreen.setAccessible(username, "Username", "Enter your username");
        BaseScreen.setAccessible(password, "Password", "Enter your password");
        username.setToolTipText("Enter your username");
        password.setToolTipText("Enter your password");

        // ActionListeners on the text fields: Enter moves to password, then logs in
        username.addActionListener(e -> password.requestFocusInWindow());
        password.addActionListener(e -> attemptLogin());

        JButton login = BaseScreen.button("Login", true, "Sign in (Alt+L)");
        login.addActionListener(e -> attemptLogin());

        JLabel forgot = new JLabel("Forgot Password?");
        forgot.setForeground(BaseScreen.PRIMARY);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgot.addMouseListener(new MouseAdapter() {       // MouseListener
            @Override public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(LoginScreen.this,
                        "Please contact the system administrator to reset your password.",
                        "Forgot password", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        g.gridy = 0; form.add(heading, g);
        g.gridy = 1; form.add(new JLabel("Username"), g);
        g.gridy = 2; form.add(username, g);
        g.gridy = 3; form.add(new JLabel("Password"), g);
        g.gridy = 4; form.add(password, g);
        g.gridy = 5; g.insets = new Insets(16, 60, 8, 60); form.add(login, g);
        g.gridy = 6; form.add(forgot, g);
        return form;
    }

    private void attemptLogin() {
        String[] user = DataStore.authenticate(username.getText().trim(),
                new String(password.getPassword()));
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            password.setText("");
            password.requestFocusInWindow();
            return;
        }
        username.setText("");
        password.setText("");
        Session.start(user);
        frame.showApp(user[1]);
    }
}