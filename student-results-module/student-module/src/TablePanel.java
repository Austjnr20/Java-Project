import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Base class: a read-only table with a Refresh button. */
public abstract class TablePanel extends JPanel {
    private final DefaultTableModel model;
    private final JLabel status = new JLabel();

    protected TablePanel(String... columns) {
        super(new BorderLayout(8, 8));
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.WEST);
        bottom.add(refresh, BorderLayout.EAST);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    protected abstract List<Object[]> load() throws Exception;

    public final void refresh() {
        model.setRowCount(0);
        try {
            List<Object[]> rows = load();
            rows.forEach(model::addRow);
            status.setText(rows.isEmpty() ? "No records found." : rows.size() + " record(s)");
        } catch (Exception ex) {
            status.setText("Could not load data.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
