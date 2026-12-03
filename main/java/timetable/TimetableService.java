
package timetable;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;

public class TimetableService {

    public boolean addTimetable(
            String courseCode,
            String assessmentType,
            String examDate,
            String startTime,
            String endTime,
            String semester,
            String academicYear) {

        String sql = "INSERT INTO exam_timetable " +
                "(course_code, assessment_type, exam_date, " +
                "start_time, end_time, semester, academic_year) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, courseCode);
            pst.setString(2, assessmentType);
            pst.setString(3, examDate);
            pst.setString(4, startTime);
            pst.setString(5, endTime);
            pst.setString(6, semester);
            pst.setString(7, academicYear);

            pst.executeUpdate();

            System.out.println("Timetable added successfully!");
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to add timetable.");
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet viewTimetables() {

        String sql = "SELECT * FROM exam_timetable";

        try {
            Connection conn = DBConnection.getConnection();

            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(sql);

            return rs;

        } catch (SQLException e) {

            System.out.println("Failed to retrieve timetables.");
            e.printStackTrace();

            return null;
        }
    }

}

