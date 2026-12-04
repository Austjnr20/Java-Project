package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DepartmentDAO {

    public Map<String, String> getAllDepartments() {

        Map<String, String> departments = new LinkedHashMap<>();

        String sql = "SELECT DeptId, name FROM Department ORDER BY name";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            while (rs.next()) {

                String departmentId = rs.getString("DeptId");
                String departmentName = rs.getString("name");

                departments.put(departmentId, departmentName);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error retrieving departments: " + e.getMessage()
            );
        }

        return departments;
    }
}
