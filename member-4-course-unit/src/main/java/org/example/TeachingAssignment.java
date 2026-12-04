package org.example;

public class TeachingAssignment {

    private int assignmentId;
    private String staffId;
    private String courseCode;
    private String academicYear;
    private String semester;

    // Constructor
    public TeachingAssignment(int assignmentId, String staffId,
                              String courseCode,
                              String academicYear,
                              String semester) {

        this.assignmentId = assignmentId;
        this.staffId = staffId;
        this.courseCode = courseCode;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    // Getters
    public int getAssignmentId() {
        return assignmentId;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public String getSemester() {
        return semester;
    }

    // Setters
    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }
}