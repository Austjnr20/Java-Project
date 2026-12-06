import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Read-only exam/test timetable for the faculty.
 * Tick "My course units only" to narrow it to the papers you teach.
 */
public class StaffTimetableView extends JPanel {

    private final String staffId;
    private final StaffDAO dao = new StaffDAO();

    private final JCheckBox onlyMine = new JCheckBox("My course units only");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel countLabel = new JLabel(" ");
    private final DefaultTableModel model;

    public StaffTimetableView(String staffId) {
        this.staffId = staffId;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.add(onlyMine);
        top.add(refreshButton);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Course Code", "Course Unit", "Type", "Date", "Start", "End", "Room"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(countLabel, BorderLayout.SOUTH);

        onlyMine.addActionListener(e -> loadTimetable());
        refreshButton.addActionListener(e -> loadTimetable());

        loadTimetable();
    }

    private void loadTimetable() {
        try {
            List<StaffDAO.TimetableRow> rows = dao.getTimetable(staffId, onlyMine.isSelected());
            model.setRowCount(0);
            for (StaffDAO.TimetableRow r : rows) {
                model.addRow(new Object[]{
                        r.courseCode, r.courseName, r.examType,
                        r.examDate, trimSeconds(r.startTime), trimSeconds(r.endTime),
                        r.room == null ? "Not allocated" : r.room
                });
            }
            countLabel.setText(rows.size() + " slot(s) shown");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not load timetable", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** 09:00:00 -> 09:00 */
    private static String trimSeconds(String time) {
        return (time != null && time.length() >= 5) ? time.substring(0, 5) : time;
    }
}
