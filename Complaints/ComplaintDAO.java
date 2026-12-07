package Complaints;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {
    public boolean submit(Complaint complaint) throws SQLException {
        String sql = "INSERT INTO complaint "
                + "(student_no, course_code, staff_id, component, message) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, complaint.getStudentNo());
            statement.setString(2, complaint.getCourseCode());
            statement.setInt(3, complaint.getStaffId());
            statement.setString(4, complaint.getComponent());
            statement.setString(5, complaint.getMessage());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Complaint> findByStudent(String studentNo) throws SQLException {
        return query(
                "SELECT * FROM complaint WHERE student_no = ? ORDER BY date_submitted DESC",
                studentNo);
    }

    public List<Complaint> findByStaff(int staffId) throws SQLException {
        return query(
                "SELECT * FROM complaint WHERE staff_id = ? ORDER BY date_submitted DESC",
                staffId);
    }

    public List<Complaint> findAll() throws SQLException {
        return query("SELECT * FROM complaint ORDER BY date_submitted DESC");
    }

    public boolean respond(int complaintId, int staffId, String response, String status)
            throws SQLException {
        if (!"RESOLVED".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException("Complaint status must be RESOLVED or REJECTED.");
        }
        if (response == null || response.trim().isEmpty()) {
            throw new IllegalArgumentException("A response is required.");
        }

        String sql = "UPDATE complaint SET response = ?, status = ?, date_responded = NOW() "
                + "WHERE complaint_id = ? AND staff_id = ? AND status = 'PENDING'";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, response.trim());
            statement.setString(2, status);
            statement.setInt(3, complaintId);
            statement.setInt(4, staffId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<String> coursesWithResults(String studentNo) throws SQLException {
        List<String> courseCodes = new ArrayList<>();
        String sql = "SELECT DISTINCT code FROM results WHERE student_no = ? ORDER BY code";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentNo);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    courseCodes.add(results.getString("code"));
                }
            }
        }
        return courseCodes;
    }

    public int lecturerFor(String courseCode) throws SQLException {
        String sql = "SELECT staff_id FROM teaching_assignment WHERE code = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, courseCode);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? results.getInt("staff_id") : -1;
            }
        }
    }

    private List<Complaint> query(String sql, Object... parameters) throws SQLException {
        List<Complaint> complaints = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < parameters.length; index++) {
                statement.setObject(index + 1, parameters[index]);
            }

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Complaint complaint = new Complaint();
                    complaint.setComplaintId(results.getInt("complaint_id"));
                    complaint.setStudentNo(results.getString("student_no"));
                    complaint.setCourseCode(results.getString("course_code"));
                    complaint.setStaffId(results.getInt("staff_id"));
                    complaint.setComponent(results.getString("component"));
                    complaint.setMessage(results.getString("message"));
                    complaint.setDateSubmitted(results.getTimestamp("date_submitted"));
                    complaint.setStatus(results.getString("status"));
                    complaint.setResponse(results.getString("response"));
                    complaint.setDateResponded(results.getTimestamp("date_responded"));
                    complaints.add(complaint);
                }
            }
        }
        return complaints;
    }
}
