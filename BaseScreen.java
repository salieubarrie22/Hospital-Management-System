package hms;

import javax.swing.*;
import java.awt.*;

/** Shared look, helpers and accessibility setup for every screen. */
public abstract class BaseScreen extends JPanel {
    public static final Color PRIMARY    = new Color(0x1565C0);   // blue, good contrast with white
    public static final Color BACKGROUND = new Color(0xF4F8FD);
    public static final Color GREY       = new Color(0x757575);

    protected BaseScreen(String title) {
        super(new BorderLayout(0, 16));                  // BorderLayout: NORTH / CENTER / SOUTH regions
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(PRIMARY);
        setAccessible(heading, title, "Screen title: " + title);
        add(heading, BorderLayout.NORTH);
    }

    protected void setBody(JComponent body) {
        add(body, BorderLayout.CENTER);
    }

    /** Polymorphic: every screen must define how it reloads its own data. */
    public abstract void refresh();

    // ----- helpers shared by all screens -----

    protected static JButton button(String text, boolean primary, String tooltip) {
        JButton b = new JButton(text);
        b.setMnemonic(text.charAt(0));                   // keyboard shortcut: Alt + first letter
        b.setToolTipText(tooltip);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBackground(primary ? PRIMARY : GREY);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        setAccessible(b, text, tooltip);
        return b;
    }

    /** Sets the name and description that screen readers announce. */
    protected static void setAccessible(JComponent c, String name, String description) {
        c.getAccessibleContext().setAccessibleName(name);
        c.getAccessibleContext().setAccessibleDescription(description);
    }

    /** A small label stacked above a field. Also names the field for screen readers. */
    protected static JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        setAccessible(field, text, "Enter " + text);
        p.add(label, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /** Shows a dialog with one text field per label. Returns the typed values, or null if cancelled. */
    protected static String[] askFields(Component parent, String dialogTitle, String... labels) {
        JTextField[] fields = new JTextField[labels.length];
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            fields[i] = new JTextField(18);
            form.add(fields[i]);
        }
        int choice = JOptionPane.showConfirmDialog(parent, form, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return null;
        String[] values = new String[labels.length];
        for (int i = 0; i < labels.length; i++) values[i] = fields[i].getText().trim();
        return values;
    }

    protected static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }
}