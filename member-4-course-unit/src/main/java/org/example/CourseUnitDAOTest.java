package org.example;

public class CourseUnitDAOTest {

    public static void main(String[] args) {

        CourseUnitDAO dao = new CourseUnitDAO();

        // Create a test course unit
        CourseUnit courseUnit = new CourseUnit(
                "COMP330",
                "Database Systems",
                3,
                "CITO1"
        );

        //  Create
        System.out.println("===== CREATE TEST =====");

        boolean added = dao.addCourseUnit(courseUnit);

        if (added) {
            System.out.println("Course unit added successfully!");
        } else {
            System.out.println("Failed to add course unit.");
        }

        //  Read
        System.out.println("\n===== READ TEST =====");

        for (CourseUnit unit : dao.getAllCourseUnits()) {

            System.out.println("Course Code: " + unit.getCode());
            System.out.println("Course Name: " + unit.getName());
            System.out.println("Credit Units: " + unit.getCreditUnits());
            System.out.println("Home Department: " + unit.getHomeDept());

            System.out.println("-------------------------");
        }
    }
}