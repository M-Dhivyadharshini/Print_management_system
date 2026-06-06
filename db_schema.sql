-- Placement Training Management System Schema (MySQL)
-- Run this in MySQL Workbench / CLI

DROP DATABASE IF EXISTS placement_training;
CREATE DATABASE placement_training;
USE placement_training;

-- ----------------------------
-- Admins
-- ----------------------------
CREATE TABLE admins (
  admin_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL
);

-- ----------------------------
-- Students
-- ----------------------------
CREATE TABLE students (
  student_id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  phone VARCHAR(20),
  college VARCHAR(120),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Courses
-- ----------------------------
CREATE TABLE courses (
  course_id INT AUTO_INCREMENT PRIMARY KEY,
  course_name VARCHAR(120) NOT NULL UNIQUE,
  description TEXT,
  duration_weeks INT DEFAULT 4
);

-- ----------------------------
-- Enrollments
-- ----------------------------
CREATE TABLE enrollments (
  enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_id INT NOT NULL,
  enrolled_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  progress_percent INT NOT NULL DEFAULT 0,
  UNIQUE (student_id, course_id),
  CONSTRAINT fk_enr_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_enr_course FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ----------------------------
-- Questions
-- Multiple choice questions for mock tests
-- ----------------------------
CREATE TABLE questions (
  question_id INT AUTO_INCREMENT PRIMARY KEY,
  course_id INT NOT NULL,
  question_text TEXT NOT NULL,
  option_a VARCHAR(255) NOT NULL,
  option_b VARCHAR(255) NOT NULL,
  option_c VARCHAR(255) NOT NULL,
  option_d VARCHAR(255) NOT NULL,
  correct_option CHAR(1) NOT NULL,
  difficulty VARCHAR(20) DEFAULT 'medium',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_q_course FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
  CONSTRAINT chk_correct_option CHECK (correct_option IN ('A','B','C','D'))
);

-- ----------------------------
-- Results
-- Stores each mock test attempt
-- ----------------------------
CREATE TABLE results (
  result_id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_id INT NOT NULL,
  question_count INT NOT NULL,
  correct_count INT NOT NULL,
  score_percent INT NOT NULL,
  taken_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (student_id, course_id, taken_on),
  CONSTRAINT fk_res_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_res_course FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ----------------------------
-- Admin sample data
-- ----------------------------
INSERT INTO admins (username, password) VALUES
('admin1', 'admin123'),
('admin2', 'admin123');

-- ----------------------------
-- Course sample data
-- ----------------------------
INSERT INTO courses (course_name, description, duration_weeks) VALUES
('Java Fundamentals', 'Core Java basics, OOP concepts, collections.', 4),
('DSA for Interviews', 'Algorithms and data structures for interviews.', 6),
('SQL & JDBC', 'SQL queries and JDBC database connectivity.', 4);

-- ----------------------------
-- Questions sample data
-- Java Fundamentals (course_id = 1)
-- ----------------------------
INSERT INTO questions (course_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
(1, 'Which keyword is used to inherit properties in Java?', 'implements', 'extends', 'inherits', 'instanceof', 'B', 'easy'),
(1, 'Which collection does not allow duplicate elements?', 'List', 'Set', 'Queue', 'Map', 'B', 'easy'),
(1, 'Which is a correct way to handle exceptions in Java?', 'try-catch', 'if-else', 'switch-case', 'foreach', 'A', 'easy'),
(1, 'What is polymorphism?', 'One form', 'Many forms', 'No forms', 'Only inheritance', 'B', 'medium');

-- SQL & JDBC (course_id = 3)
INSERT INTO questions (course_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
(3, 'Which JDBC class is used to create a connection?', 'DriverManager', 'Statement', 'ResultSet', 'PreparedStatement', 'A', 'easy'),
(3, 'PreparedStatement is pre-compiled to improve which aspect?', 'UI rendering', 'Security and performance', 'File size', 'Network speed only', 'B', 'medium'),
(3, 'Which SQL keyword is used to filter rows?', 'GROUP BY', 'WHERE', 'HAVING', 'ORDER BY', 'B', 'easy');

