package com.kisii.examallocation;

public class StudentCandidate {

    private int studentId;
    private String registrationNumber;
    private String firstName;
    private String lastName;
    private String email;

    public StudentCandidate(
            int studentId,
            String registrationNumber,
            String firstName,
            String lastName,
            String email
    ) {
        this.studentId = studentId;
        this.registrationNumber = registrationNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return registrationNumber + " - " + getFullName();
    }
}