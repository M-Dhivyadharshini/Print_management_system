import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public Admin login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM admins WHERE username=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(rs.getInt("admin_id"), rs.getString("username"), rs.getString("password"));
                }
            }
        }
        return null;
    }

    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students(full_name,email,username,password,phone,college) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getUsername());
            ps.setString(4, s.getPassword());
            ps.setString(5, s.getPhone());
            ps.setString(6, s.getCollege());
            ps.executeUpdate();
        }
    }

    public void deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
    }

    public void updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET full_name=?, email=?, username=?, password=?, phone=?, college=? WHERE student_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getUsername());
            ps.setString(4, s.getPassword());
            ps.setString(5, s.getPhone());
            ps.setString(6, s.getCollege());
            ps.setInt(7, s.getStudentId());
            ps.executeUpdate();
        }
    }

    public List<Student> listStudents() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY student_id";
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setFullName(rs.getString("full_name"));
                s.setEmail(rs.getString("email"));
                s.setUsername(rs.getString("username"));
                s.setPassword(rs.getString("password"));
                s.setPhone(rs.getString("phone"));
                s.setCollege(rs.getString("college"));
                students.add(s);
            }
        }
        return students;
    }

    public void addQuestion(Question q) throws SQLException {
        String sql = "INSERT INTO questions(course_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, q.getCourseId());
            ps.setString(2, q.getQuestionText());
            ps.setString(3, q.getOptionA());
            ps.setString(4, q.getOptionB());
            ps.setString(5, q.getOptionC());
            ps.setString(6, q.getOptionD());
            ps.setString(7, String.valueOf(Character.toUpperCase(q.getCorrectOption())));
            ps.setString(8, q.getDifficulty());
            ps.executeUpdate();
        }
    }

    public List<Question> listQuestionsByCourse(int courseId) throws SQLException {
        String sql = "SELECT * FROM questions WHERE course_id=?";
        List<Question> qs = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question q = new Question();
                    q.setQuestionId(rs.getInt("question_id"));
                    q.setCourseId(rs.getInt("course_id"));
                    q.setQuestionText(rs.getString("question_text"));
                    q.setOptionA(rs.getString("option_a"));
                    q.setOptionB(rs.getString("option_b"));
                    q.setOptionC(rs.getString("option_c"));
                    q.setOptionD(rs.getString("option_d"));
                    q.setCorrectOption(rs.getString("correct_option").charAt(0));
                    q.setDifficulty(rs.getString("difficulty"));
                    qs.add(q);
                }
            }
        }
        return qs;
    }

    public List<String> viewStudentScores(int courseId) throws SQLException {
        String sql = "SELECT s.student_id, s.full_name, r.score_percent, r.taken_on " +
                "FROM results r JOIN students s ON r.student_id=s.student_id " +
                "WHERE r.course_id=? ORDER BY r.taken_on DESC";
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(
                            "StudentID=" + rs.getInt("student_id") +
                                    ", Name=" + rs.getString("full_name") +
                                    ", Score=" + rs.getInt("score_percent") + "%" +
                                    ", TakenOn=" + rs.getTimestamp("taken_on")
                    );
                }
            }
        }
        return rows;
    }

    public String generateReport() throws SQLException {
        // Simple aggregate report (course-wise average)
        String sql = "SELECT c.course_name, AVG(r.score_percent) AS avg_score, COUNT(*) AS attempts " +
                "FROM courses c LEFT JOIN results r ON c.course_id=r.course_id " +
                "GROUP BY c.course_id, c.course_name ORDER BY c.course_name";
        StringBuilder sb = new StringBuilder();
        sb.append("\n===== Report: Course-wise Avg Score =====\n");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append(rs.getString("course_name"))
                        .append(" | AvgScore=")
                        .append(rs.getDouble("avg_score"))
                        .append(" | Attempts=")
                        .append(rs.getInt("attempts"))
                        .append("\n");
            }
        }
        return sb.toString();
    }

    public List<String> listStudentsForSelection() throws SQLException {
        String sql = "SELECT student_id, full_name, username FROM students ORDER BY student_id";
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(rs.getInt("student_id") + " - " + rs.getString("full_name") + " (" + rs.getString("username") + ")");
            }
        }
        return rows;
    }
}

