
CREATE DATABASE IF NOT EXISTS university_exams;
USE university_exams;


CREATE TABLE student (student_no VARCHAR(20) PRIMARY KEY, registration_no VARCHAR(30) UNIQUE, name VARCHAR(100));


CREATE TABLE course_unit (code VARCHAR(15) PRIMARY KEY, name VARCHAR(100), credit_units INT);


CREATE TABLE results (student_no VARCHAR(20), code VARCHAR(15), course_work DECIMAL(5,2), exam DECIMAL(5,2),
  PRIMARY KEY (student_no, code),
  FOREIGN KEY (student_no) REFERENCES student(student_no), FOREIGN KEY (code) REFERENCES course_unit(code));


CREATE TABLE room (room_id INT PRIMARY KEY, room_name VARCHAR(50), capacity INT);


CREATE TABLE exam_timetable (exam_id INT PRIMARY KEY, code VARCHAR(15), exam_type VARCHAR(10), exam_date DATE, start_time TIME,
  FOREIGN KEY (code) REFERENCES course_unit(code));


CREATE TABLE seat_allocation (exam_id INT, student_no VARCHAR(20), room_id INT, seat_no INT,
  PRIMARY KEY (exam_id, student_no), UNIQUE (exam_id, room_id, seat_no),
  FOREIGN KEY (exam_id) REFERENCES exam_timetable(exam_id),
  FOREIGN KEY (student_no) REFERENCES student(student_no), FOREIGN KEY (room_id) REFERENCES room(room_id));



INSERT INTO student VALUES ('S001','IN13/00147/24','SAMWEL OOGA');
INSERT INTO course_unit VALUES ('COMP 305','Object Oriented Programming II',3), ('COMP 315','EMERGING TECH',3);
INSERT INTO results VALUES ('S001','COMP 305',29,69), ('S001','COMP 315',27,70);
INSERT INTO room VALUES (1,'Sample Hall',60);
INSERT INTO exam_timetable VALUES (1,'COMP 305','EXAM','2026-12-14','09:00:00'), (2,'COMP 315','TEST','2026-12-10','14:00:00');
INSERT INTO seat_allocation VALUES (1,'S001',1,12), (2,'S001',1,7);
