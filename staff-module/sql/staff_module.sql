-- Staff module: test schema + sample data (MySQL).
-- ONLY for testing on your own machine. Your group's shared database
-- already has these tables; if you run this against it, you may clash
-- with other members' scripts. Check column names against the group schema.

CREATE DATABASE IF NOT EXISTS exam_management;
USE exam_management;

CREATE TABLE IF NOT EXISTS department (
    dept_id   VARCHAR(10) PRIMARY KEY,
    name      VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS staff (
    staff_id      VARCHAR(10) PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    `rank`        VARCHAR(50),
    date_of_birth DATE,
    gender        VARCHAR(10),
    dept_id       VARCHAR(10),
    FOREIGN KEY (dept_id) REFERENCES department(dept_id)
);

CREATE TABLE IF NOT EXISTS student (
    student_no      VARCHAR(20) PRIMARY KEY,
    registration_no VARCHAR(30),
    name            VARCHAR(100) NOT NULL,
    date_of_birth   DATE,
    gender          VARCHAR(10),
    nationality     VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS course_unit (
    code         VARCHAR(10) PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    credit_units INT,
    home_dept    VARCHAR(10),
    FOREIGN KEY (home_dept) REFERENCES department(dept_id)
);

CREATE TABLE IF NOT EXISTS teaching_assignment (
    staff_id    VARCHAR(10),
    course_code VARCHAR(10),
    PRIMARY KEY (staff_id, course_code),
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id),
    FOREIGN KEY (course_code) REFERENCES course_unit(code)
);

CREATE TABLE IF NOT EXISTS results (
    student_no  VARCHAR(20),
    code        VARCHAR(10),
    course_work DECIMAL(5,2) NULL,
    exam        DECIMAL(5,2) NULL,
    PRIMARY KEY (student_no, code),
    FOREIGN KEY (student_no) REFERENCES student(student_no),
    FOREIGN KEY (code) REFERENCES course_unit(code)
);

CREATE TABLE IF NOT EXISTS room (
    room_id   INT PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL,
    capacity  INT
);

CREATE TABLE IF NOT EXISTS exam_timetable (
    timetable_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code  VARCHAR(10),
    exam_type    VARCHAR(20),   -- 'Test' or 'Exam'
    exam_date    DATE,
    start_time   TIME,
    end_time     TIME,
    room_id      INT NULL,
    FOREIGN KEY (course_code) REFERENCES course_unit(code),
    FOREIGN KEY (room_id) REFERENCES room(room_id)
);

-- ---------- sample data ----------
INSERT IGNORE INTO department VALUES ('CS', 'Computer Science'), ('MATH', 'Mathematics');

INSERT IGNORE INTO staff (staff_id, name, `rank`, date_of_birth, gender, dept_id) VALUES
 ('S001', 'Dr. Achieng Otieno', 'Senior Lecturer', '1980-04-12', 'F', 'CS'),
 ('S002', 'Mr. Kamau Mwangi',   'Lecturer',        '1985-09-30', 'M', 'CS');

INSERT IGNORE INTO student (student_no, registration_no, name, gender, nationality) VALUES
 ('2024001', 'IN13/00001/24', 'Alice Wanjiru', 'F', 'Kenyan'),
 ('2024002', 'IN13/00002/24', 'Brian Omondi',  'M', 'Kenyan'),
 ('2024003', 'IN13/00003/24', 'Cynthia Atieno','F', 'Kenyan'),
 ('2024004', 'IN13/00004/24', 'David Kiprop',  'M', 'Kenyan');

INSERT IGNORE INTO course_unit (code, name, credit_units, home_dept) VALUES
 ('COMP305', 'Object Oriented Programming II', 3, 'CS'),
 ('COMP330', 'Library Systems Development',    3, 'CS'),
 ('COMP310', 'Database Systems',               3, 'CS');

-- S001 teaches COMP305 and COMP330; S002 teaches COMP310 (use to test the access rule)
INSERT IGNORE INTO teaching_assignment VALUES
 ('S001', 'COMP305'), ('S001', 'COMP330'), ('S002', 'COMP310');

INSERT IGNORE INTO results (student_no, code, course_work, exam) VALUES
 ('2024001', 'COMP305', 24, 55), ('2024002', 'COMP305', 18, NULL),
 ('2024003', 'COMP305', 27, 61), ('2024004', 'COMP305', NULL, NULL),
 ('2024001', 'COMP330', 22, 48), ('2024002', 'COMP330', 25, 52),
 ('2024001', 'COMP310', 20, 40), ('2024003', 'COMP310', 28, 66);

INSERT IGNORE INTO room VALUES (1, 'LT1', 200), (2, 'Lab A', 60);

INSERT INTO exam_timetable (course_code, exam_type, exam_date, start_time, end_time, room_id) VALUES
 ('COMP305', 'Exam', '2026-12-14', '09:00:00', '12:00:00', 1),
 ('COMP330', 'Exam', '2026-12-15', '14:00:00', '17:00:00', 2),
 ('COMP310', 'Exam', '2026-12-16', '09:00:00', '12:00:00', 1);
