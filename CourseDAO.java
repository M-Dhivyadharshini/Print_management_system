import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> listCourses() throws SQLException {
        String sql = "SELECT * FROM courses";
        List<Course> courses = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Course c = new Course();
                c.setCourseId(rs.getInt("course_id"));
                c.setCourseName(rs.getString("course_name"));
                c.setDescription(rs.getString("description"));
                c.setDurationWeeks(rs.getInt("duration_weeks"));
                courses.add(c);
            }
        }
        return courses;
    }

    public void enroll(int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO enrollments(student_id, course_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public void updateProgress(int studentId, int courseId, int progressPercent) throws SQLException {
        String sql = "UPDATE enrollments SET progress_percent=? WHERE student_id=? AND course_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, progressPercent);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            ps.executeUpdate();
        }
    }

    public int getProgressPercent(int studentId, int courseId) throws SQLException {
        String sql = "SELECT progress_percent FROM enrollments WHERE student_id=? AND course_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<String> viewCourseProgress(int studentId) throws SQLException {
        // Keep it simple for console output: course name + progress
        String sql = "SELECT c.course_name, e.progress_percent " +
                "FROM enrollments e JOIN courses c ON e.course_id=c.course_id " +
                "WHERE e.student_id=? ORDER BY c.course_name";
        List<String> progress = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    progress.add(rs.getString("course_name") + " - " + rs.getInt("progress_percent") + "%");
                }
            }
        }
        return progress;
    }
}

