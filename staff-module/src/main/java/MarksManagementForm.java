import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * View and edit results (course work + exam) for the course units
 * the logged-in lecturer teaches.
 */
public class MarksManagementForm extends JPanel {

    // Change these to match your university's marking scheme.
    private static final double MAX_COURSEWORK = 30;
    private static final double MAX_EXAM = 70;

    private static final int COL_STUDENT_NO = 0;
    private static final int COL_NAME = 1;
    private static final int COL_COURSEWORK = 2;
    private static final int COL_EXAM = 3;
    private static final int COL_TOTAL = 4;

    private final String staffId;
    private final StaffDAO dao = new StaffDAO();

    private final JComboBox<StaffDAO.CourseUnit> courseCombo = new JComboBox<>();
    private final JButton loadButton = new JButton("Load Results");
    private final JButton saveButton = new JButton("Save Changes");
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultTableModel model;
    private final JTable table;

    private String loadedCourseCode = null;
    private boolean loading = false;
    private boolean dirty = false;

    public MarksManagementForm(String staffId) {
        this.staffId = staffId;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ----- top bar -----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Course unit:"));
        courseCombo.setPrototypeDisplayValue(new StaffDAO.CourseUnit("COMP000", "A reasonably long course unit name"));
        top.add(courseCombo);
        top.add(loadButton);
        add(top, BorderLayout.NORTH);

        // ----- table -----
        String[] columns = {
                "Student No", "Student Name",
                "Course Work (/" + (int) MAX_COURSEWORK + ")",
                "Exam (/" + (int) MAX_EXAM + ")",
                "Total (/" + (int) (MAX_COURSEWORK + MAX_EXAM) + ")"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == COL_COURSEWORK || column == COL_EXAM;
            }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(COL_COURSEWORK).setCellRenderer(center);
        table.getColumnModel().getColumn(COL_EXAM).setCellRenderer(center);
        table.getColumnModel().getColumn(COL_TOTAL).setCellRenderer(center);

        model.addTableModelListener(e -> {
            if (loading) return;
            int col = e.getColumn();
            if (col == COL_COURSEWORK || col == COL_EXAM) {
                dirty = true;
                refreshTotal(e.getFirstRow());
                setStatus("Unsaved changes", true);
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- bottom bar -----
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(saveButton);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        loadButton.addActionListener(e -> onLoad());
        saveButton.addActionListener(e -> onSave());
        saveButton.setEnabled(false);

        loadCourseUnits();
    }

    // ---------- loading ----------

    private void loadCourseUnits() {
        try {
            List<StaffDAO.CourseUnit> courses = dao.getCourseUnits(staffId);
            for (StaffDAO.CourseUnit c : courses) {
                courseCombo.addItem(c);
            }
            if (courses.isEmpty()) {
                loadButton.setEnabled(false);
                setStatus("You have no course units assigned yet. Ask the administrator.", true);
            } else {
                setStatus("Choose a course unit and click Load Results.", false);
            }
        } catch (SQLException ex) {
            showDbError("Could not load your course units", ex);
        }
    }

    private void onLoad() {
        if (!confirmDiscardChanges()) return;
        StaffDAO.CourseUnit selected = (StaffDAO.CourseUnit) courseCombo.getSelectedItem();
        if (selected == null) return;

        try {
            List<StaffDAO.ResultRow> rows = dao.getResults(staffId, selected.code);
            loading = true;
            model.setRowCount(0);
            for (StaffDAO.ResultRow r : rows) {
                model.addRow(new Object[]{
                        r.studentNo, r.studentName,
                        r.courseWork == null ? "" : r.courseWork,
                        r.exam == null ? "" : r.exam,
                        ""
                });
            }
            for (int i = 0; i < model.getRowCount(); i++) {
                refreshTotal(i);
            }
            loading = false;
            loadedCourseCode = selected.code;
            dirty = false;
            saveButton.setEnabled(!rows.isEmpty());
            setStatus(rows.size() + " student(s) loaded for " + selected.code, false);
        } catch (SQLException ex) {
            loading = false;
            showDbError("Could not load results", ex);
        }
    }

    // ---------- saving ----------

    private void onSave() {
        if (loadedCourseCode == null) return;
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }

        List<StaffDAO.ResultRow> rows = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            String studentNo = String.valueOf(model.getValueAt(i, COL_STUDENT_NO));
            String studentName = String.valueOf(model.getValueAt(i, COL_NAME));
            try {
                Double cw = parseMark(model.getValueAt(i, COL_COURSEWORK), MAX_COURSEWORK, "Course work");
                Double exam = parseMark(model.getValueAt(i, COL_EXAM), MAX_EXAM, "Exam");
                rows.add(new StaffDAO.ResultRow(studentNo, studentName, cw, exam));
            } catch (IllegalArgumentException ex) {
                table.setRowSelectionInterval(i, i);
                JOptionPane.showMessageDialog(this,
                        "Row " + (i + 1) + " (" + studentNo + "): " + ex.getMessage(),
                        "Invalid mark", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            dao.saveResults(staffId, loadedCourseCode, rows);
            dirty = false;
            setStatus("Saved " + rows.size() + " record(s) for " + loadedCourseCode, false);
            JOptionPane.showMessageDialog(this, "Results saved successfully.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDbError("Could not save results", ex);
        }
    }

    // ---------- helpers ----------

    /** Blank -> null. Otherwise must be a number from 0 to max. */
    private Double parseMark(Object value, double max, String label) {
        String text = value == null ? "" : value.toString().trim();
        if (text.isEmpty()) return null;
        double d;
        try {
            d = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a number (got \"" + text + "\").");
        }
        if (Double.isNaN(d) || Double.isInfinite(d) || d < 0 || d > max) {
            throw new IllegalArgumentException(label + " must be between 0 and " + (int) max + ".");
        }
        return d;
    }

    private void refreshTotal(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        String result;
        try {
            Double cw = parseMark(model.getValueAt(row, COL_COURSEWORK), MAX_COURSEWORK, "Course work");
            Double ex = parseMark(model.getValueAt(row, COL_EXAM), MAX_EXAM, "Exam");
            result = (cw == null && ex == null)
                    ? ""
                    : String.valueOf((cw == null ? 0 : cw) + (ex == null ? 0 : ex));
        } catch (IllegalArgumentException e) {
            result = "invalid";
        }
        boolean was = loading;
        loading = true; // don't treat the total update as a user edit
        model.setValueAt(result, row, COL_TOTAL);
        loading = was;
    }

    private boolean confirmDiscardChanges() {
        if (!dirty) return true;
        int choice = JOptionPane.showConfirmDialog(this,
                "You have unsaved changes. Discard them?",
                "Unsaved changes", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    private void setStatus(String text, boolean warning) {
        statusLabel.setText(text);
        statusLabel.setForeground(warning ? new java.awt.Color(170, 90, 0) : java.awt.Color.DARK_GRAY);
    }

    private void showDbError(String title, SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
        setStatus(title, true);
    }
}
