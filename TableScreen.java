package hms;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

/** Base class for Patients, Doctors, Medical Records and Users screens. */
public abstract class TableScreen extends BaseScreen {
    protected final DefaultTableModel model;
    protected final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField search = new JTextField(24);
    private final String addText;

    protected TableScreen(String title, String[] columns, String searchHint, String addText) {
        super(title);
        this.addText = addText;

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }  // read-only
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        setAccessible(table, title + " table", "Table listing " + title.toLowerCase());

        // MouseListener: double-click a row
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    onRowActivated(table.convertRowIndexToModel(table.getSelectedRow()));
                }
            }
        });

        // DocumentListener: filter the table as the user types
        setAccessible(search, "Search " + title, searchHint);
        search.setToolTipText(searchHint);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        setBody(buildTableBody());
    }

    private JComponent buildTableBody() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(search, BorderLayout.CENTER);

        if (addText != null) {
            JButton addButton = button(addText, true, addText);
            addButton.addActionListener(e -> onAdd());   // ActionListener as a lambda
            toolbar.add(addButton, BorderLayout.EAST);
        }

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(toolbar, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        return body;
    }

    private void applyFilter() {
        String text = search.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));   // case-insensitive
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Object[] row : loadRows()) model.addRow(row);
    }

    // ----- hooks that each subclass fills in (polymorphism) -----
    protected abstract List<Object[]> loadRows();
    protected abstract void onAdd();
    protected void onRowActivated(int modelRow) { }     // optional: double-click behaviour
}