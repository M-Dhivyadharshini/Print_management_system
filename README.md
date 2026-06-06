# Placement Training Management System (Core Java + JDBC + MySQL)

Menu-driven console application.

## 1) Prerequisites
- JDK 8+
- MySQL Server
- MySQL Connector/J (JDBC driver jar) available locally

## 2) Create Database
1. Open MySQL Workbench (or run in MySQL CLI).
2. Execute:
   - `db_schema.sql`

This creates database `placement_training` and tables:
- `students`, `admins`, `courses`, `enrollments`, `questions`, `results`

### Sample Admin Credentials
- `admin1` / `admin123`
- `admin2` / `admin123`

### Sample Courses
- Java Fundamentals (auto inserted)
- DSA for Interviews
- SQL & JDBC

## 3) Add JDBC Driver to Classpath
Download MySQL Connector/J (e.g., `mysql-connector-j-8.x.x.jar`).

Example (adjust jar path):

## 4) Compile
From the project folder (`placement_management_system`), compile all files.

### Windows (cmd)
```bat
javac -cp "<PATH_TO_JAR>" *.java
```
Example:
```bat
javac -cp "C:\\mysql-connector-j-8.4.0\\mysql-connector-j-8.4.0.jar" *.java
```

## 5) Run
```bat
java -cp "<PATH_TO_JAR>;." Main
```
Example:
```bat
java -cp "C:\\mysql-connector-j-8.4.0\\mysql-connector-j-8.4.0.jar;." Main
```

## 6) How to Use (Quick Walkthrough)
1. **Student Registration**
   - Choose `2` from main menu.
   - Enter student details.
2. **Student Login**
   - Choose `1`.
   - Login with your username/password.
3. **View/Enroll Courses**
   - `3` lists courses.
   - `4` enrolls in a course.
4. **Mock Test**
   - `6` takes a mock test for a selected course.
   - Timer is simulated per question.
   - Score is stored in `results` table.
5. **Admin Login**
   - Choose `3`.
   - Use admin1/admin123.
6. **Add Questions**
   - `5` lets admin add MCQ questions.
7. **View Scores & Reports**
   - `6` shows student scores per course.
   - `7` shows a course-wise average report.

## 7) Output Examples (Indicative)
### Main Menu
```
=== Placement Training Management System ===

1. Student Login
2. Student Registration
3. Admin Login
0. Exit
```

### Mock Test Result
```
=== Mock Test Completed ===
Correct: 2/4
Score: 50%
--- Correct Answers ---
Q1 Correct=B | Your=B
Q2 Correct=B | Your=A
Q3 Correct=A | Your=A
Q4 Correct=B | Your=(no answer)
Result stored and course progress updated to 50%.
```

## Notes
- Passwords in this demo are stored as plain text for simplicity (not for production).
- The timer reads from console using a background thread; if time expires, answer is treated as unanswered.

