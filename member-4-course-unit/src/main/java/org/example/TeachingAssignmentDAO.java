package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TeachingAssignmentDAO {


    // Add  Teaching  ASssignment


    public boolean addTeachingAssignment(TeachingAssignment assignment) {

        String sql = """
                INSERT INTO TeachingAssignment
                (staffId, courseCode, academicYear, semester)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, assignment.getStaffId());
            statement.setString(2, assignment.getCourseCode());
            statement.setString(3, assignment.getAcademicYear());
            statement.setString(4, assignment.getSemester());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error adding teaching assignment:");
            e.printStackTrace();

            return false;
        }
    }


    // Get Teaching Assignment

    public List<TeachingAssignment> getAllTeachingAssignments() {

        List<TeachingAssignment> assignments = new ArrayList<>();

        String sql = """
                SELECT assignmentId, staffId, courseCode,
                       academicYear, semester
                FROM TeachingAssignment
                ORDER BY assignmentId DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                TeachingAssignment assignment = new TeachingAssignment(
                        resultSet.getInt("assignmentId"),
                        resultSet.getString("staffId"),
                        resultSet.getString("courseCode"),
                        resultSet.getString("academicYear"),
                        resultSet.getString("semester")
                );

                assignments.add(assignment);
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving teaching assignments:");
            e.printStackTrace();
        }

        return assignments;
    }

    // ==========================================
    // UPDATE TEACHING ASSIGNMENT
    // ==========================================

    public boolean updateTeachingAssignment(TeachingAssignment assignment) {

        String sql = """
                UPDATE TeachingAssignment
                SET staffId = ?,
                    courseCode = ?,
                    academicYear = ?,
                    semester = ?
                WHERE assignmentId = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, assignment.getStaffId());
            statement.setString(2, assignment.getCourseCode());
            statement.setString(3, assignment.getAcademicYear());
            statement.setString(4, assignment.getSemester());
            statement.setInt(5, assignment.getAssignmentId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error updating teaching assignment:");
            e.printStackTrace();

            return false;
        }
    }


    // Delete Teaching Assignment

    public boolean deleteTeachingAssignment(int assignmentId) {

        String sql = """
                DELETE FROM TeachingAssignment
                WHERE assignmentId = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, assignmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error deleting teaching assignment:");
            e.printStackTrace();

            return false;
        }
    }


    // GET assignment by  ID


    public TeachingAssignment getTeachingAssignmentById(int assignmentId) {

        String sql = """
                SELECT assignmentId, staffId, courseCode,
                       academicYear, semester
                FROM TeachingAssignment
                WHERE assignmentId = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, assignmentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new TeachingAssignment(
                            resultSet.getInt("assignmentId"),
                            resultSet.getString("staffId"),
                            resultSet.getString("courseCode"),
                            resultSet.getString("academicYear"),
                            resultSet.getString("semester")
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving assignment:");
            e.printStackTrace();
        }

        return null;
    }


    // Staff Member dropdown


    public Map<String, String> getAllStaff() {

        Map<String, String> staffMembers = new LinkedHashMap<>();

        String sql = """
                SELECT staffId, name
                FROM Staff
                ORDER BY name
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String staffId = resultSet.getString("staffId");
                String staffName = resultSet.getString("name");

                staffMembers.put(staffId, staffName);
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving staff members:");
            e.printStackTrace();
        }

        return staffMembers;
    }
}
