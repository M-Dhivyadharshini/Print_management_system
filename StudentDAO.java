import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public Student register(Student s) throws SQLException {
        String sql = "INSERT INTO students(full_name,email,username,password,phone,college) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getFullName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getUsername());
            ps.setString(4, s.getPassword());
            ps.setString(5, s.getPhone());
            ps.setString(6, s.getCollege());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    s.setStudentId(rs.getInt(1));
                }
            }
        }
        return s;
    }

    public Student login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM students WHERE username=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public Student getById(int studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public void updateProfile(Student s) throws SQLException {
        String sql = "UPDATE students SET full_name=?, email=?, phone=?, college=? WHERE student_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getCollege());
            ps.setInt(5, s.getStudentId());
            ps.executeUpdate();
        }
    }

    public List<Course> listEnrolledCourses(int studentId) throws SQLException {
        String sql = "SELECT c.course_id, c.course_name, c.description, c.duration_weeks " +
                "FROM enrollments e JOIN courses c ON e.course_id=c.course_id " +
                "WHERE e.student_id=?";
        List<Course> courses = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setCourseId(rs.getInt("course_id"));
                    c.setCourseName(rs.getString("course_name"));
                    c.setDescription(rs.getString("description"));
                    c.setDurationWeeks(rs.getInt("duration_weeks"));
                    courses.add(c);
                }
            }
        }
        return courses;
    }

    public List<Result> viewTestResults(int studentId) throws SQLException {
        String sql = "SELECT * FROM results WHERE student_id=? ORDER BY taken_on DESC";
        List<Result> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Result r = new Result();
                    r.setResultId(rs.getInt("result_id"));
                    r.setStudentId(rs.getInt("student_id"));
                    r.setCourseId(rs.getInt("course_id"));
                    r.setQuestionCount(rs.getInt("question_count"));
                    r.setCorrectCount(rs.getInt("correct_count"));
                    r.setScorePercent(rs.getInt("score_percent"));
                    // MySQL TIMESTAMP -> java.sql.Timestamp
                    java.sql.Timestamp ts = rs.getTimestamp("taken_on");
                    if (ts != null) r.setTakenOn(ts.toLocalDateTime());
                    results.add(r);
                }
            }
        }
        return results;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setUsername(rs.getString("username"));
        s.setPassword(rs.getString("password"));
        s.setPhone(rs.getString("phone"));
        s.setCollege(rs.getString("college"));

        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) s.setCreatedAt(ts.toLocalDateTime());
        return s;
    }

    public void saveResult(Result r) throws SQLException {
        String sql = "INSERT INTO results(student_id,course_id,question_count,correct_count,score_percent) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getStudentId());
            ps.setInt(2, r.getCourseId());
            ps.setInt(3, r.getQuestionCount());
            ps.setInt(4, r.getCorrectCount());
            ps.setInt(5, r.getScorePercent());
            ps.executeUpdate();
        }
    }
}

