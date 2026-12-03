package complaints;

import java.sql.Timestamp;

public class Complaint {
    private int complaintId;
    private String studentNo;
    private String courseCode;
    private int staffId;
    private String component;      // COURSEWORK or EXAM
    private String message;
    private Timestamp dateSubmitted;
    private String status;         // PENDING, RESOLVED or REJECTED
    private String response;
    private Timestamp dateResponded;

    public Complaint() { }

    // Used when a student submits a new complaint
    public Complaint(String studentNo, String courseCode, int staffId,
                     String component, String message) {
        this.studentNo = studentNo;
        this.courseCode = courseCode;
        this.staffId = staffId;
        this.component = component;
        this.message = message;
        this.status = "PENDING";
    }

    // getters and setters for every field (see below)
}