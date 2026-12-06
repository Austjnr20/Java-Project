package com.kisii.examallocation;

import java.time.LocalDate;
import java.time.LocalTime;

public class AllocationSummary {

    private final int allocationId;
    private final String courseCode;
    private final String courseName;
    private final String roomName;
    private final int roomCapacity;
    private final LocalDate examDate;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int candidateCount;

    public AllocationSummary(
            int allocationId,
            String courseCode,
            String courseName,
            String roomName,
            int roomCapacity,
            LocalDate examDate,
            LocalTime startTime,
            LocalTime endTime,
            int candidateCount
    ) {
        this.allocationId = allocationId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.roomName = roomName;
        this.roomCapacity = roomCapacity;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.candidateCount = candidateCount;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getRoomName() {
        return roomName;
    }

    public int getRoomCapacity() {
        return roomCapacity;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCandidateCount() {
        return candidateCount;
    }
}