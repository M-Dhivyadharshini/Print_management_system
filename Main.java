import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Placement Training Management System (Core Java + JDBC + MySQL) ===");

        while (true) {
            System.out.println("\n1. Student Login\n2. Student Registration\n3. Admin Login\n0. Exit");
            int choice = readInt("Select option: ");

            try {
                if (choice == 1) {
                    studentLoginFlow();
                } else if (choice == 2) {
                    studentRegistrationFlow();
                } else if (choice == 3) {
                    adminLoginFlow();
                } else if (choice == 0) {
                    System.out.println("Exiting...");
                    return;
                } else {
                    System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // -------------------- Student flows --------------------

    private static void studentRegistrationFlow() throws SQLException {
        System.out.println("\n--- Student Registration ---");

        Student s = new Student();
        System.out.print("Full Name: ");
        s.setFullName(sc.nextLine().trim());

        System.out.print("Email: ");
        s.setEmail(sc.nextLine().trim());

        System.out.print("Username: ");
        s.setUsername(sc.nextLine().trim());

        System.out.print("Password: ");
        s.setPassword(sc.nextLine().trim());

        System.out.print("Phone (optional): ");
        s.setPhone(sc.nextLine().trim());

        System.out.print("College (optional): ");
        s.setCollege(sc.nextLine().trim());

        StudentDAO dao = new StudentDAO();
        Student created = dao.register(s);
        System.out.println("Registered successfully! StudentID=" + created.getStudentId());
    }

    private static void studentLoginFlow() throws SQLException {
        System.out.println("\n--- Student Login ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        StudentDAO dao = new StudentDAO();
        Student s = dao.login(username, password);
        if (s == null) {
            System.out.println("Invalid credentials.");
            return;
        }

        System.out.println("Login successful. Welcome, " + s.getFullName());
        studentMenu(s);
    }

    private static void studentMenu(Student s) throws SQLException {
        StudentDAO studentDAO = new StudentDAO();
        CourseDAO courseDAO = new CourseDAO();
        AdminDAO adminDAO = new AdminDAO();

        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. View Profile");
            System.out.println("2. Update Profile");
            System.out.println("3. View Training Courses");
            System.out.println("4. Enroll in Course");
            System.out.println("5. View Course Progress");
            System.out.println("6. Take Mock Test");
            System.out.println("7. View Test Results");
            System.out.println("0. Logout");

            int ch = readInt("Choose: ");
            if (ch == 0) return;

            if (ch == 1) {
                Student latest = studentDAO.getById(s.getStudentId());
                System.out.println(latest);
            } else if (ch == 2) {
                Student latest = studentDAO.getById(s.getStudentId());
                System.out.print("Full Name (" + latest.getFullName() + "): ");
                String v = sc.nextLine().trim();
                if (!v.isEmpty()) latest.setFullName(v);

                System.out.print("Email (" + latest.getEmail() + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) latest.setEmail(v);

                System.out.print("Phone (" + (latest.getPhone() == null ? "" : latest.getPhone()) + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) latest.setPhone(v);

                System.out.print("College (" + (latest.getCollege() == null ? "" : latest.getCollege()) + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) latest.setCollege(v);

                studentDAO.updateProfile(latest);
                s = studentDAO.getById(s.getStudentId());
                System.out.println("Profile updated.");
            } else if (ch == 3) {
                List<Course> courses = courseDAO.listCourses();
                System.out.println("\n--- Available Courses ---");
                for (Course c : courses) {
                    System.out.println(c.getCourseId() + ": " + c.getCourseName() + " (" + c.getDurationWeeks() + " weeks)");
                    System.out.println("   " + c.getDescription());
                }
            } else if (ch == 4) {
                List<Course> courses = courseDAO.listCourses();
                System.out.println("\nEnter course_id to enroll:");
                for (Course c : courses) {
                    System.out.println(c.getCourseId() + ": " + c.getCourseName());
                }
                int courseId = readInt("course_id: ");
                courseDAO.enroll(s.getStudentId(), courseId);
                System.out.println("Enrolled successfully.");
            } else if (ch == 5) {
                System.out.println("\n--- Your Course Progress ---");
                List<String> progress = courseDAO.viewCourseProgress(s.getStudentId());
                if (progress.isEmpty()) {
                    System.out.println("No enrollments yet.");
                } else {
                    for (String row : progress) {
                        System.out.println(row);
                    }
                }
            } else if (ch == 6) {
                System.out.println("\n--- Take Mock Test ---");
                List<Course> courses = courseDAO.listCourses();
                System.out.println("Select course_id:");
                for (Course c : courses) {
                    System.out.println(c.getCourseId() + ": " + c.getCourseName());
                }
                int courseId = readInt("course_id: ");

                // Take test: fetch questions
                List<Question> questions = adminDAO.listQuestionsByCourse(courseId);
                if (questions.isEmpty()) {
                    System.out.println("No questions available for this course yet.");
                    continue;
                }

                int timePerQuestionSeconds = 15;
                System.out.println("Starting mock test. Time per question: " + timePerQuestionSeconds + "s");

                int correct = 0;
                int total = questions.size();

                Map<Integer, Character> userAnswers = new HashMap<>();
                for (int i = 0; i < questions.size(); i++) {
                    Question q = questions.get(i);
                    System.out.println("\nQ" + (i + 1) + ": " + q.getQuestionText());
                    System.out.println("A) " + q.getOptionA());
                    System.out.println("B) " + q.getOptionB());
                    System.out.println("C) " + q.getOptionC());
                    System.out.println("D) " + q.getOptionD());
                    System.out.println("Enter option (A/B/C/D). You have " + timePerQuestionSeconds + " seconds.");

                    Character answer = readTimedOption(timePerQuestionSeconds);
                    if (answer == null) {
                        System.out.println("Time's up! Marked as wrong.");
                    } else {
                        System.out.println("You selected: " + answer);
                    }

                    userAnswers.put(q.getQuestionId(), answer);
                    if (answer != null && Character.toUpperCase(answer) == Character.toUpperCase(q.getCorrectOption())) {
                        correct++;
                    }
                }

                int scorePercent = (int) Math.round((correct * 100.0) / total);
                System.out.println("\n=== Mock Test Completed ===");
                System.out.println("Correct: " + correct + "/" + total);
                System.out.println("Score: " + scorePercent + "%");

                // Display correct answers
                System.out.println("\n--- Correct Answers ---");
                for (int i = 0; i < questions.size(); i++) {
                    Question q = questions.get(i);
                    Character ua = userAnswers.get(q.getQuestionId());
                    System.out.println("Q" + (i + 1) + " Correct=" + q.getCorrectOption() + " | Your=" + (ua == null ? "(no answer)" : ua));
                }

                // Store result
                Result r = new Result();
                r.setStudentId(s.getStudentId());
                r.setCourseId(courseId);
                r.setQuestionCount(total);
                r.setCorrectCount(correct);
                r.setScorePercent(scorePercent);
                studentDAO.saveResult(r);

                // Update progress (simple rule: progress = max(current, scorePercent))
                int currentProgress = courseDAO.getProgressPercent(s.getStudentId(), courseId);
                int newProgress = Math.max(currentProgress, scorePercent);
                courseDAO.updateProgress(s.getStudentId(), courseId, newProgress);

                System.out.println("Result stored and course progress updated to " + newProgress + "%. ");

            } else if (ch == 7) {
                List<Result> results = studentDAO.viewTestResults(s.getStudentId());
                System.out.println("\n--- Test Results ---");
                if (results.isEmpty()) {
                    System.out.println("No results found.");
                } else {
                    for (Result r : results) {
                        System.out.println(r);
                    }
                }
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    // -------------------- Admin flows --------------------

    private static void adminLoginFlow() throws SQLException {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        AdminDAO dao = new AdminDAO();
        Admin a = dao.login(username, password);
        if (a == null) {
            System.out.println("Invalid admin credentials.");
            return;
        }

        System.out.println("Admin login successful. Welcome " + a.getUsername());
        adminMenu();
    }

    private static void adminMenu() throws SQLException {
        AdminDAO adminDAO = new AdminDAO();
        CourseDAO courseDAO = new CourseDAO();
        StudentDAO studentDAO = new StudentDAO();

        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add Student");
            System.out.println("2. Delete Student");
            System.out.println("3. Update Student Details");
            System.out.println("4. List Students");
            System.out.println("5. Add Mock Test Question");
            System.out.println("6. View Student Scores (by course)");
            System.out.println("7. Generate Reports");
            System.out.println("0. Logout");

            int ch = readInt("Choose: ");
            if (ch == 0) return;

            if (ch == 1) {
                Student s = new Student();
                System.out.print("Full Name: ");
                s.setFullName(sc.nextLine().trim());
                System.out.print("Email: ");
                s.setEmail(sc.nextLine().trim());
                System.out.print("Username: ");
                s.setUsername(sc.nextLine().trim());
                System.out.print("Password: ");
                s.setPassword(sc.nextLine().trim());
                System.out.print("Phone (optional): ");
                s.setPhone(sc.nextLine().trim());
                System.out.print("College (optional): ");
                s.setCollege(sc.nextLine().trim());
                adminDAO.addStudent(s);
                System.out.println("Student added.");
            } else if (ch == 2) {
                int studentId = readInt("Enter student_id to delete: ");
                adminDAO.deleteStudent(studentId);
                System.out.println("Student deleted (if existed)." );
            } else if (ch == 3) {
                int studentId = readInt("Enter student_id to update: ");
                Student s = studentDAO.getById(studentId);
                if (s == null) {
                    System.out.println("Student not found.");
                    continue;
                }
                System.out.print("Full Name (" + s.getFullName() + "): ");
                String v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setFullName(v);
                System.out.print("Email (" + s.getEmail() + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setEmail(v);
                System.out.print("Username (" + s.getUsername() + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setUsername(v);
                System.out.print("Password (hidden in real apps, but enter to update) : ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setPassword(v);
                System.out.print("Phone (" + (s.getPhone() == null ? "" : s.getPhone()) + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setPhone(v);
                System.out.print("College (" + (s.getCollege() == null ? "" : s.getCollege()) + "): ");
                v = sc.nextLine().trim();
                if (!v.isEmpty()) s.setCollege(v);

                adminDAO.updateStudent(s);
                System.out.println("Student updated.");
            } else if (ch == 4) {
                List<Student> students = adminDAO.listStudents();
                System.out.println("\n--- Students ---");
                for (Student s : students) {
                    System.out.println(s);
                }
            } else if (ch == 5) {
                System.out.println("\n--- Add Question ---");
                List<Course> courses = courseDAO.listCourses();
                System.out.println("Select course_id:");
                for (Course c : courses) {
                    System.out.println(c.getCourseId() + ": " + c.getCourseName());
                }
                int courseId = readInt("course_id: ");

                Question q = new Question();
                q.setCourseId(courseId);

                System.out.print("Question Text: ");
                q.setQuestionText(sc.nextLine().trim());

                System.out.print("Option A: ");
                q.setOptionA(sc.nextLine().trim());
                System.out.print("Option B: ");
                q.setOptionB(sc.nextLine().trim());
                System.out.print("Option C: ");
                q.setOptionC(sc.nextLine().trim());
                System.out.print("Option D: ");
                q.setOptionD(sc.nextLine().trim());

                String opt = readLine("Correct option (A/B/C/D): ");
                while (!isValidOption(opt)) {
                    opt = readLine("Enter A/B/C/D only: ");
                }
                q.setCorrectOption(opt.toUpperCase().charAt(0));

                System.out.print("Difficulty (easy/medium/hard) [optional]: ");
                String diff = sc.nextLine().trim();
                if (diff.isEmpty()) diff = "medium";
                q.setDifficulty(diff);

                adminDAO.addQuestion(q);
                System.out.println("Question added.");
            } else if (ch == 6) {
                System.out.println("\nSelect course_id:");
                List<Course> courses = courseDAO.listCourses();
                for (Course c : courses) {
                    System.out.println(c.getCourseId() + ": " + c.getCourseName());
                }
                int courseId = readInt("course_id: ");
                List<String> rows = adminDAO.viewStudentScores(courseId);
                System.out.println("\n--- Scores ---");
                if (rows.isEmpty()) {
                    System.out.println("No results found.");
                } else {
                    for (String row : rows) {
                        System.out.println(row);
                    }
                }
            } else if (ch == 7) {
                System.out.println(adminDAO.generateReport());
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    // -------------------- Utility methods --------------------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static boolean isValidOption(String s) {
        if (s == null || s.isEmpty()) return false;
        char c = Character.toUpperCase(s.charAt(0));
        return c == 'A' || c == 'B' || c == 'C' || c == 'D';
    }

    // Timer simulation: reads from stdin with a time limit.
    // Note: This uses a background thread for input and is a common console approach.
    private static Character readTimedOption(int seconds) {
        final Object lock = new Object();
        final Character[] answerHolder = new Character[1];

        Thread inputThread = new Thread(() -> {
            String s = sc.nextLine().trim();
            if (isValidOption(s)) {
                synchronized (lock) {
                    answerHolder[0] = Character.toUpperCase(s.charAt(0));
                    lock.notifyAll();
                }
            } else {
                synchronized (lock) {
                    answerHolder[0] = null;
                    lock.notifyAll();
                }
            }
        });

        inputThread.setDaemon(true);
        inputThread.start();

        synchronized (lock) {
            long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(seconds);
            while (answerHolder[0] == null && System.currentTimeMillis() < deadline) {
                try {
                    lock.wait(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        // If time is up, we cannot reliably stop reading stdin,
        // but answerHolder remains null.
        return answerHolder[0];
    }
}

