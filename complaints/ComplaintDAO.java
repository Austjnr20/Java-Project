package complaints;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    // Save a new complaint
    public boolean submit(Complaint c) throws SQLException {
        String sql = "INSERT INTO complaint "
                + "(student_no, course_code, staff_id, component, message) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getStudentNo());
            ps.setString(2, c.getCourseCode());
            ps.setInt(3, c.getStaffId());
            ps.setString(4, c.getComponent());
            ps.setString(5, c.getMessage());
            return ps.executeUpdate() == 1;
        }
    }

    // Student's own history
    public List<Complaint> findByStudent(String studentNo) throws SQLException {
        return query("SELECT * FROM complaint WHERE student_no = ? "
                + "ORDER BY date_submitted DESC", studentNo);
    }

    // Complaints for one lecturer's courses
    public List<Complaint> findByStaff(int staffId) throws SQLException {
        return query("SELECT * FROM complaint WHERE staff_id = ? "
                + "ORDER BY date_submitted DESC", staffId);
    }

    // Everything, for the administrator
    public List<Complaint> findAll() throws SQLException {
        return query("SELECT * FROM complaint ORDER BY date_submitted DESC");
    }

    // Lecturer replies. The staff_id check stops a lecturer answering
    // someone else's complaint.
    public boolean respond(int complaintId, int staffId,
                           String response, String status) throws SQLException {
        String sql = "UPDATE complaint SET response = ?, status = ?, "
                + "date_responded = NOW() "
                + "WHERE complaint_id = ? AND staff_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, response);
            ps.setString(2, status);
            ps.setInt(3, complaintId);
            ps.setInt(4, staffId);
            return ps.executeUpdate() == 1;
        }
    }

    // Courses the student has a result for (fills the course dropdown)
    public List<String> coursesWithResults(String studentNo) throws SQLException {
        List<String> codes = new ArrayList<>();
        String sql = "SELECT code FROM results WHERE student_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) codes.add(rs.getString("code"));
            }
        }
        return codes;
    }

    // The lecturer who teaches a course, or -1 if nobody is assigned
    public int lecturerFor(String courseCode) throws SQLException {
        String sql = "SELECT staff_id FROM teaching_assignment "
                + "WHERE code = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("staff_id") : -1;
            }
        }
    }

    // Shared helper: run a SELECT and turn each row into a Complaint
    private List<Complaint> query(String sql, Object... params) throws SQLException {
        List<Complaint> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Complaint c = new Complaint();
                    c.setComplaintId(rs.getInt("complaint_id"));
                    c.setStudentNo(rs.getString("student_no"));
                    c.setCourseCode(rs.getString("course_code"));
                    c.setStaffId(rs.getInt("staff_id"));
                    c.setComponent(rs.getString("component"));
                    c.setMessage(rs.getString("message"));
                    c.setDateSubmitted(rs.getTimestamp("date_submitted"));
                    c.setStatus(rs.getString("status"));
                    c.setResponse(rs.getString("response"));
                    c.setDateResponded(rs.getTimestamp("date_responded"));
                    list.add(c);
                }
            }
        }
        return list;
    }
}