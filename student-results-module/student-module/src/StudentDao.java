import java.sql.*;
import java.util.*;

public class StudentDao {

    public String studentName(String studentNo) throws SQLException {
        List<Object[]> r = query("SELECT name, registration_no FROM student WHERE student_no = ?", studentNo);
        return r.isEmpty() ? null : r.get(0)[0] + " (" + r.get(0)[1] + ")";
    }

    public List<Object[]> results(String studentNo) throws SQLException {
        List<Object[]> out = new ArrayList<>();
        String sql = "SELECT c.code, c.name, c.credit_units, r.course_work, r.exam "
                   + "FROM results r JOIN course_unit c ON c.code = r.code "
                   + "WHERE r.student_no = ? ORDER BY c.code";
        for (Object[] row : query(sql, studentNo)) {
            Number cw = (Number) row[3], ex = (Number) row[4];
            boolean complete = cw != null && ex != null;
            Double total = complete ? cw.doubleValue() + ex.doubleValue() : null;
            out.add(new Object[]{row[0], row[1], row[2], cw, ex, total,
                    complete ? Grading.grade(total) : "Incomplete"});
        }
        return out;
    }

    public List<Object[]> timetable(String studentNo) throws SQLException {
        String sql = "SELECT t.code, c.name, t.exam_type, t.exam_date, t.start_time "
                   + "FROM exam_timetable t JOIN course_unit c ON c.code = t.code "
                   + "WHERE t.code IN (SELECT code FROM results WHERE student_no = ?) "
                   + "ORDER BY t.exam_date, t.start_time";
        return query(sql, studentNo);
    }

    public List<Object[]> seats(String studentNo) throws SQLException {
        String sql = "SELECT t.code, t.exam_type, t.exam_date, t.start_time, m.room_name, s.seat_no "
                   + "FROM seat_allocation s "
                   + "JOIN exam_timetable t ON t.exam_id = s.exam_id "
                   + "JOIN room m ON m.room_id = s.room_id "
                   + "WHERE s.student_no = ? ORDER BY t.exam_date, t.start_time";
        return query(sql, studentNo);
    }

    private List<Object[]> query(String sql, String studentNo) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[n];
                    for (int i = 0; i < n; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                return rows;
            }
        }
    }
}
