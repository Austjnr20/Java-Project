import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for the Staff module.
 *
 * Tables used (adjust names here if your group's schema differs):
 *   staff(staff_id, name, ...)
 *   course_unit(code, name, ...)
 *   teaching_assignment(staff_id, course_code)
 *   student(student_no, name, ...)
 *   results(student_no, code, course_work, exam)
 *   exam_timetable(course_code, exam_type, exam_date, start_time, end_time, room_id)
 *   room(room_id, room_name, capacity)
 *
 * Every results query/update is restricted to course units the staff member
 * teaches (via teaching_assignment), so a lecturer can never touch another
 * lecturer's paper.
 */
public class StaffDAO {

    // ---------- simple data holders ----------

    public static class CourseUnit {
        public final String code;
        public final String name;

        public CourseUnit(String code, String name) {
            this.code = code;
            this.name = name;
        }

        @Override
        public String toString() {
            return code + " - " + name;
        }
    }

    public static class ResultRow {
        public final String studentNo;
        public final String studentName;
        public Double courseWork; // null = not yet entered
        public Double exam;       // null = not yet entered

        public ResultRow(String studentNo, String studentName, Double courseWork, Double exam) {
            this.studentNo = studentNo;
            this.studentName = studentName;
            this.courseWork = courseWork;
            this.exam = exam;
        }
    }

    public static class TimetableRow {
        public final String courseCode;
        public final String courseName;
        public final String examType;
        public final String examDate;
        public final String startTime;
        public final String endTime;
        public final String room;

        public TimetableRow(String courseCode, String courseName, String examType,
                            String examDate, String startTime, String endTime, String room) {
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.examType = examType;
            this.examDate = examDate;
            this.startTime = startTime;
            this.endTime = endTime;
            this.room = room;
        }
    }

    // ---------- queries ----------

    public String getStaffName(String staffId) throws SQLException {
        String sql = "SELECT name FROM staff WHERE staff_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("name") : null;
            }
        }
    }

    /** Course units this staff member teaches. */
    public List<CourseUnit> getCourseUnits(String staffId) throws SQLException {
        String sql = "SELECT c.code, c.name FROM course_unit c "
                   + "JOIN teaching_assignment t ON t.course_code = c.code "
                   + "WHERE t.staff_id = ? ORDER BY c.code";
        List<CourseUnit> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CourseUnit(rs.getString("code"), rs.getString("name")));
                }
            }
        }
        return list;
    }

    public boolean teaches(Connection con, String staffId, String courseCode) throws SQLException {
        String sql = "SELECT 1 FROM teaching_assignment WHERE staff_id = ? AND course_code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, staffId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** All results for one course unit, only if the staff member teaches it. */
    public List<ResultRow> getResults(String staffId, String courseCode) throws SQLException {
        String sql = "SELECT r.student_no, s.name, r.course_work, r.exam "
                   + "FROM results r "
                   + "JOIN student s ON s.student_no = r.student_no "
                   + "WHERE r.code = ? "
                   + "AND EXISTS (SELECT 1 FROM teaching_assignment t "
                   + "            WHERE t.staff_id = ? AND t.course_code = r.code) "
                   + "ORDER BY r.student_no";
        List<ResultRow> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.setString(2, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ResultRow(
                            rs.getString("student_no"),
                            rs.getString("name"),
                            getNullableDouble(rs, "course_work"),
                            getNullableDouble(rs, "exam")));
                }
            }
        }
        return list;
    }

    /**
     * Saves all rows in ONE transaction: either every mark is saved or none is.
     */
    public void saveResults(String staffId, String courseCode, List<ResultRow> rows) throws SQLException {
        String sql = "UPDATE results SET course_work = ?, exam = ? "
                   + "WHERE student_no = ? AND code = ? "
                   + "AND EXISTS (SELECT 1 FROM teaching_assignment t "
                   + "            WHERE t.staff_id = ? AND t.course_code = ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (!teaches(con, staffId, courseCode)) {
                throw new SQLException("You are not assigned to teach " + courseCode + ".");
            }
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (ResultRow r : rows) {
                    setNullableDouble(ps, 1, r.courseWork);
                    setNullableDouble(ps, 2, r.exam);
                    ps.setString(3, r.studentNo);
                    ps.setString(4, courseCode);
                    ps.setString(5, staffId);
                    ps.setString(6, courseCode);
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Exam/test timetable. onlyMine=false gives the whole faculty timetable. */
    public List<TimetableRow> getTimetable(String staffId, boolean onlyMine) throws SQLException {
        String sql = "SELECT e.course_code, c.name AS course_name, e.exam_type, "
                   + "e.exam_date, e.start_time, e.end_time, r.room_name "
                   + "FROM exam_timetable e "
                   + "JOIN course_unit c ON c.code = e.course_code "
                   + "LEFT JOIN room r ON r.room_id = e.room_id "
                   + (onlyMine
                        ? "WHERE e.course_code IN (SELECT course_code FROM teaching_assignment WHERE staff_id = ?) "
                        : "")
                   + "ORDER BY e.exam_date, e.start_time";
        List<TimetableRow> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (onlyMine) {
                ps.setString(1, staffId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TimetableRow(
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            rs.getString("exam_type"),
                            rs.getString("exam_date"),
                            rs.getString("start_time"),
                            rs.getString("end_time"),
                            rs.getString("room_name")));
                }
            }
        }
        return list;
    }

    // ---------- helpers ----------

    private static Double getNullableDouble(ResultSet rs, String column) throws SQLException {
        double v = rs.getDouble(column);
        return rs.wasNull() ? null : v;
    }

    private static void setNullableDouble(PreparedStatement ps, int index, Double value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DECIMAL);
        } else {
            ps.setDouble(index, value);
        }
    }
}
