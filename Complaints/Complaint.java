package Complaints;

import javax.swing.*;
import java.sql.Timestamp;

public class Complaint {
    private int complaintId;
    private String studentNo;
    private String courseCode;
    private int staffId;
    private String component;
    private String message;
    private Timestamp dateSubmitted;
    private String status;
    private String response;
    private Timestamp dateResponded;

    public Complaint() {
    }

    public Complaint(String studentNo, String courseCode, int staffId, String component, String message) {
        this.studentNo = studentNo;
        this.courseCode = courseCode;
        this.staffId = staffId;
        this.component = component;
        this.message = message;
        this.status = "PENDING";
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getDateSubmitted() {
        return dateSubmitted;
    }

    public void setDateSubmitted(Timestamp dateSubmitted) {
        this.dateSubmitted = dateSubmitted;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public Timestamp getDateResponded() {
        return dateResponded;
    }

    public void setDateResponded(Timestamp dateResponded) {
        this.dateResponded = dateResponded;
    }
}
