CREATE DATABASE IF NOT EXISTS exam_system;
USE exam_system;

CREATE TABLE student (
    student_no      INT AUTO_INCREMENT PRIMARY KEY,
    registration_no VARCHAR(20) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    date_of_birth   DATE NOT NULL,
    gender          VARCHAR(10) NOT NULL,
    nationality     VARCHAR(50) NOT NULL
);