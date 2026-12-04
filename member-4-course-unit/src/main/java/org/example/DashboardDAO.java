package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {


    // Total Course unit


    public int getTotalCourseUnits() {

        String sql = "SELECT COUNT(*) FROM CourseUnit";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error counting course units:");
            e.printStackTrace();
        }

        return 0;
    }


    // Total Credit Units


    public int getTotalCreditUnits() {

        String sql =
                "SELECT COALESCE(SUM(creditUnits), 0) FROM CourseUnit";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error calculating credit units:");
            e.printStackTrace();
        }

        return 0;
    }


    // Total Departments


    public int getTotalDepartments() {

        String sql = "SELECT COUNT(*) FROM Department";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error counting departments:");
            e.printStackTrace();
        }

        return 0;
    }




    public int getTotalTeachingAssignments() {

        String sql = "SELECT COUNT(*) FROM TeachingAssignment";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error counting teaching assignments:");
            e.printStackTrace();
        }

        return 0;
    }
}
