package com.kisii.examallocation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class SeatAllocationService {

    // ---------------------------------------------------------
    // 1. CHECK ROOM AVAILABILITY
    // ---------------------------------------------------------

    public boolean isRoomAvailable(
            int roomId,
            int requiredStudents,
            LocalDate examDate,
            LocalTime startTime,
            LocalTime endTime
    ) throws SQLException {

        validateExaminationDetails(
                roomId, requiredStudents, examDate, startTime, endTime
        );

        String roomSql = """
                SELECT capacity
                FROM room
                WHERE room_id = ?
                """;

        String conflictSql = """
                SELECT COUNT(*)
                FROM room_allocation
                WHERE room_id = ?
                  AND exam_date = ?
                  AND start_time < ?
                  AND end_time > ?
                """;

        try (Connection conn = DBConnection.getConnection()) {

            int capacity;

            try (PreparedStatement stmt = conn.prepareStatement(roomSql)) {

                stmt.setInt(1, roomId);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        return false;
                    }

                    capacity = rs.getInt("capacity");
                }
            }

            if (requiredStudents > capacity) {
                return false;
            }

            try (PreparedStatement stmt =
                         conn.prepareStatement(conflictSql)) {

                stmt.setInt(1, roomId);
                stmt.setDate(2, java.sql.Date.valueOf(examDate));
                stmt.setTime(3, java.sql.Time.valueOf(endTime));
                stmt.setTime(4, java.sql.Time.valueOf(startTime));

                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() && rs.getInt(1) == 0;
                }
            }
        }
    }

    // ---------------------------------------------------------
    // 2. GET ALL REGISTERED STUDENTS
    // ---------------------------------------------------------

    public List<StudentCandidate> getAllStudents() throws SQLException {

        List<StudentCandidate> students = new ArrayList<>();

        String sql = """
                SELECT student_id,
                       registration_number,
                       first_name,
                       last_name,
                       email
                FROM students
                ORDER BY registration_number
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                students.add(new StudentCandidate(
                        rs.getInt("student_id"),
                        rs.getString("registration_number"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email")
                ));
            }
        }

        return students;
    }

    // ---------------------------------------------------------
    // 3. ALLOCATE ROOMS AND RANDOMLY ASSIGN SPACED SEATS
    // ---------------------------------------------------------

    public int allocateSeats(
            int roomId,
            String courseUnitCode,
            LocalDate examDate,
            LocalTime startTime,
            LocalTime endTime,
            List<StudentCandidate> selectedStudents
    ) throws SQLException {

        if (courseUnitCode == null || courseUnitCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Course unit code is required."
            );
        }

        if (selectedStudents == null || selectedStudents.isEmpty()) {
            throw new IllegalArgumentException(
                    "Select at least one examination candidate."
            );
        }

        validateExaminationDetails(
                roomId,
                selectedStudents.size(),
                examDate,
                startTime,
                endTime
        );

        Set<Integer> studentIds = new HashSet<>();
        Set<String> registrationNumbers = new HashSet<>();

        for (StudentCandidate student : selectedStudents) {

            if (student == null
                    || student.getStudentId() <= 0
                    || student.getRegistrationNumber() == null
                    || student.getRegistrationNumber().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid student information detected."
                );
            }

            if (!studentIds.add(student.getStudentId())
                    || !registrationNumbers.add(
                            student.getRegistrationNumber().trim()
                    )) {

                throw new IllegalArgumentException(
                        "Duplicate students are not allowed."
                );
            }
        }

        // Create a separate list and randomize the students.
        List<StudentCandidate> shuffledStudents =
                new ArrayList<>(selectedStudents);

        Collections.shuffle(shuffledStudents);

        String roomSql = """
                SELECT capacity
                FROM room
                WHERE room_id = ?
                FOR UPDATE
                """;

        String conflictSql = """
                SELECT COUNT(*)
                FROM room_allocation
                WHERE room_id = ?
                  AND exam_date = ?
                  AND start_time < ?
                  AND end_time > ?
                """;

        String duplicateExamSql = """
                SELECT COUNT(*)
                FROM room_allocation
                WHERE course_unit_code = ?
                  AND exam_date = ?
                  AND start_time = ?
                """;

        String allocationSql = """
                INSERT INTO room_allocation
                (room_id, course_unit_code, exam_date, start_time, end_time)
                VALUES (?, ?, ?, ?, ?)
                """;

        String seatSql = """
                INSERT INTO seat_allocation
                (allocation_id, student_no, seat_number)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Verify and lock the selected room.
                int capacity;

                try (PreparedStatement stmt =
                             conn.prepareStatement(roomSql)) {

                    stmt.setInt(1, roomId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalStateException(
                                    "The selected room does not exist."
                            );
                        }

                        capacity = rs.getInt("capacity");
                    }
                }

                int candidateCount = shuffledStudents.size();

                if (capacity <= 0 || candidateCount > capacity) {
                    throw new IllegalStateException(
                            "The selected room does not have enough capacity."
                    );
                }

                // Check for overlapping room allocations.
                try (PreparedStatement stmt =
                             conn.prepareStatement(conflictSql)) {

                    stmt.setInt(1, roomId);
                    stmt.setDate(2, java.sql.Date.valueOf(examDate));
                    stmt.setTime(3, java.sql.Time.valueOf(endTime));
                    stmt.setTime(4, java.sql.Time.valueOf(startTime));

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException(
                                    "This room is already allocated "
                                    + "during the selected examination period."
                            );
                        }
                    }
                }

                // Prevent duplicate allocations for the same examination.
                try (PreparedStatement stmt =
                             conn.prepareStatement(duplicateExamSql)) {

                    stmt.setString(1, courseUnitCode.trim());
                    stmt.setDate(2, java.sql.Date.valueOf(examDate));
                    stmt.setTime(3, java.sql.Time.valueOf(startTime));

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException(
                                    "This course examination already "
                                    + "has a room allocation."
                            );
                        }
                    }
                }

                // Save the room allocation.
                int allocationId;

                try (PreparedStatement stmt = conn.prepareStatement(
                        allocationSql,
                        Statement.RETURN_GENERATED_KEYS
                )) {

                    stmt.setInt(1, roomId);
                    stmt.setString(2, courseUnitCode.trim());
                    stmt.setDate(3, java.sql.Date.valueOf(examDate));
                    stmt.setTime(4, java.sql.Time.valueOf(startTime));
                    stmt.setTime(5, java.sql.Time.valueOf(endTime));

                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not retrieve the allocation ID."
                            );
                        }

                        allocationId = keys.getInt(1);
                    }
                }

                // -------------------------------------------------
                // RANDOMLY SELECT SPACED SEAT POSITIONS
                // -------------------------------------------------

                List<Integer> seatNumbers = new ArrayList<>();

                for (int i = 0; i < candidateCount; i++) {

                    // Divide the room into equal sections.
                    int sectionStart =
                            (int) ((long) i * capacity / candidateCount) + 1;

                    int sectionEnd =
                            (int) ((long) (i + 1) * capacity
                                    / candidateCount);

                    // Select one random seat from this section.
                    int selectedSeat = ThreadLocalRandom.current()
                            .nextInt(sectionStart, sectionEnd + 1);

                    seatNumbers.add(selectedSeat);
                }

                // Randomize which student receives each selected seat.
                Collections.shuffle(seatNumbers);

                // Save all student-seat assignments.
                try (PreparedStatement stmt =
                             conn.prepareStatement(seatSql)) {

                    for (int i = 0; i < candidateCount; i++) {

                        StudentCandidate student =
                                shuffledStudents.get(i);

                        stmt.setInt(1, allocationId);

                        stmt.setString(
                                2,
                                student.getRegistrationNumber().trim()
                        );

                        stmt.setInt(3, seatNumbers.get(i));

                        stmt.addBatch();
                    }

                    stmt.executeBatch();
                }

                // Commit the complete allocation.
                conn.commit();

                return allocationId;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }

    // ---------------------------------------------------------
    // 4. GET ONE ALLOCATION'S EXAMINATION DETAILS
    // ---------------------------------------------------------

    public AllocationSummary getAllocationSummary(
            int allocationId
    ) throws SQLException {

        String sql = """
                SELECT
                    ra.allocation_id,
                    ra.course_unit_code,
                    COALESCE(c.course_name, 'Course name unavailable')
                        AS course_name,
                    r.room_name,
                    r.capacity,
                    ra.exam_date,
                    ra.start_time,
                    ra.end_time,
                    COUNT(sa.seat_allocation_id) AS candidate_count

                FROM room_allocation ra

                INNER JOIN room r
                    ON ra.room_id = r.room_id

                LEFT JOIN courses c
                    ON ra.course_unit_code = c.course_code

                LEFT JOIN seat_allocation sa
                    ON ra.allocation_id = sa.allocation_id

                WHERE ra.allocation_id = ?

                GROUP BY
                    ra.allocation_id,
                    ra.course_unit_code,
                    c.course_name,
                    r.room_name,
                    r.capacity,
                    ra.exam_date,
                    ra.start_time,
                    ra.end_time
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, allocationId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new AllocationSummary(
                        rs.getInt("allocation_id"),
                        rs.getString("course_unit_code"),
                        rs.getString("course_name"),
                        rs.getString("room_name"),
                        rs.getInt("capacity"),
                        rs.getDate("exam_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getInt("candidate_count")
                );
            }
        }
    }

    // ---------------------------------------------------------
    // 5. GET STUDENTS AND THEIR ASSIGNED SEATS
    // ---------------------------------------------------------

    public List<AllocatedSeat> getAllocatedSeats(
            int allocationId
    ) throws SQLException {

        List<AllocatedSeat> allocatedSeats = new ArrayList<>();

        String sql = """
                SELECT
                    sa.seat_number,
                    sa.student_no,
                    COALESCE(s.first_name, 'Unknown') AS first_name,
                    COALESCE(s.last_name, 'Student') AS last_name

                FROM seat_allocation sa

                LEFT JOIN students s
                    ON sa.student_no = s.registration_number

                WHERE sa.allocation_id = ?

                ORDER BY sa.seat_number
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, allocationId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    allocatedSeats.add(new AllocatedSeat(
                            rs.getInt("seat_number"),
                            rs.getString("student_no"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    ));
                }
            }
        }

        return allocatedSeats;
    }

    // ---------------------------------------------------------
    // 6. GET ALLOCATION HISTORY
    // ---------------------------------------------------------

    public List<AllocationSummary> getAllocationHistory()
            throws SQLException {

        List<AllocationSummary> history = new ArrayList<>();

        String sql = """
                SELECT
                    ra.allocation_id,
                    ra.course_unit_code,
                    COALESCE(c.course_name, 'Course name unavailable')
                        AS course_name,
                    r.room_name,
                    r.capacity,
                    ra.exam_date,
                    ra.start_time,
                    ra.end_time,
                    COUNT(sa.seat_allocation_id) AS candidate_count

                FROM room_allocation ra

                INNER JOIN room r
                    ON ra.room_id = r.room_id

                LEFT JOIN courses c
                    ON ra.course_unit_code = c.course_code

                LEFT JOIN seat_allocation sa
                    ON ra.allocation_id = sa.allocation_id

                GROUP BY
                    ra.allocation_id,
                    ra.course_unit_code,
                    c.course_name,
                    r.room_name,
                    r.capacity,
                    ra.exam_date,
                    ra.start_time,
                    ra.end_time

                ORDER BY
                    ra.exam_date DESC,
                    ra.start_time DESC,
                    ra.allocation_id DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                history.add(new AllocationSummary(
                        rs.getInt("allocation_id"),
                        rs.getString("course_unit_code"),
                        rs.getString("course_name"),
                        rs.getString("room_name"),
                        rs.getInt("capacity"),
                        rs.getDate("exam_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getInt("candidate_count")
                ));
            }
        }

        return history;
    }

    // ---------------------------------------------------------
    // 7. VALIDATE EXAMINATION DETAILS
    // ---------------------------------------------------------

    private void validateExaminationDetails(
            int roomId,
            int requiredStudents,
            LocalDate examDate,
            LocalTime startTime,
            LocalTime endTime
    ) {

        if (roomId <= 0 || requiredStudents <= 0) {
            throw new IllegalArgumentException(
                    "Invalid room ID or student count."
            );
        }

        if (examDate == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Examination date and times are required."
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be later than start time."
            );
        }
    }

    // ---------------------------------------------------------
    // 8. DELETE AN ALLOCATION AND ITS SEAT RECORDS
    // ---------------------------------------------------------

    public boolean deleteAllocation(int allocationId)
            throws SQLException {

        if (allocationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid allocation ID."
            );
        }

        String deleteSeatsSql = """
                DELETE FROM seat_allocation
                WHERE allocation_id = ?
                """;

        String deleteAllocationSql = """
                DELETE FROM room_allocation
                WHERE allocation_id = ?
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Delete the seats first.
                try (PreparedStatement stmt =
                             conn.prepareStatement(deleteSeatsSql)) {

                    stmt.setInt(1, allocationId);
                    stmt.executeUpdate();
                }

                // Delete the room allocation.
                int deletedRows;

                try (PreparedStatement stmt =
                             conn.prepareStatement(deleteAllocationSql)) {

                    stmt.setInt(1, allocationId);
                    deletedRows = stmt.executeUpdate();
                }

                if (deletedRows == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }
}