# Placement Training Management System - TODO

## Step 1: Create project structure
- Create/ensure workspace directory `placement_management_system/` is ready.

## Step 2: Add MySQL schema + sample data
- Create `db_schema.sql` with tables: students, admins, courses, enrollments, questions, results.
- Insert sample records (admins, courses, questions).

## Step 3: Add Java source files (Core Java + OOP + Collections)
- Create model classes:
  - `Student.java`, `Admin.java`, `Course.java`, `Question.java`, `Result.java`
- Create JDBC connection helper:
  - `DBConnection.java`

## Step 4: Add DAO layer
- Create DAOs:
  - `StudentDAO.java`, `AdminDAO.java`, `CourseDAO.java`
- Implement CRUD/auth/enrollment/mock-test result persistence.

## Step 5: Implement console UI
- Create `Main.java` with menu-driven flow for:
  - Student module
  - Admin module
- Include exception handling and input validation.

## Step 6: Add documentation + run instructions
- Create `README.md` with:
  - MySQL setup
  - JDBC driver requirement
  - Compile/run commands
  - Example console output

## Step 7: Quick validation checklist
- Validate register/login ✅
- Validate profile view/update ✅
- Validate course enroll/progress ✅
- Validate admin adding questions ✅
- Validate mock test scoring + correct answers display ✅
- Validate results storage and report generation ✅


