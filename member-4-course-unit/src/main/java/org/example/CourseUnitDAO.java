package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CourseUnitDAO {

    //  Create
    public boolean addCourseUnit(CourseUnit courseUnit) {

        String sql = "INSERT INTO CourseUnit (code, name, creditUnits, homeDept) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, courseUnit.getCode());
            pstmt.setString(2, courseUnit.getName());
            pstmt.setInt(3, courseUnit.getCreditUnits());
            pstmt.setString(4, courseUnit.getHomeDept());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding course unit: " + e.getMessage());
            return false;
        }
    }


    // Read
    public List<CourseUnit> getAllCourseUnits() {

        List<CourseUnit> courseUnits = new ArrayList<>();

        String sql = "SELECT * FROM CourseUnit";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                CourseUnit courseUnit = new CourseUnit(
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("creditUnits"),
                        rs.getString("homeDept")
                );

                courseUnits.add(courseUnit);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving course units: " + e.getMessage());
        }

        return courseUnits;
    }


    // 3.  Update
    public boolean updateCourseUnit(CourseUnit courseUnit) {

        String sql = "UPDATE CourseUnit SET name = ?, creditUnits = ?, homeDept = ? WHERE code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, courseUnit.getName());
            pstmt.setInt(2, courseUnit.getCreditUnits());
            pstmt.setString(3, courseUnit.getHomeDept());
            pstmt.setString(4, courseUnit.getCode());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating course unit: " + e.getMessage());
            return false;
        }
    }


    // 4. Remove
    public boolean deleteCourseUnit(String code) {

        String sql = "DELETE FROM CourseUnit WHERE code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, code);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting course unit: " + e.getMessage());
            return false;
        }
    }


    // 5. Search
    public CourseUnit getCourseUnitByCode(String code) {

        String sql = "SELECT * FROM CourseUnit WHERE code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, code);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    return new CourseUnit(
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getInt("creditUnits"),
                            rs.getString("homeDept")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching course unit: " + e.getMessage());
        }

        return null;
    }
}
