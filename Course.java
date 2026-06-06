public class Course {
    private int courseId;
    private String courseName;
    private String description;
    private int durationWeeks;

    public Course() {
    }

    public Course(int courseId, String courseName, String description, int durationWeeks) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.description = description;
        this.durationWeeks = durationWeeks;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationWeeks() {
        return durationWeeks;
    }

    public void setDurationWeeks(int durationWeeks) {
        this.durationWeeks = durationWeeks;
    }

    @Override
    public String toString() {
        return "Course{" +
                "courseId=" + courseId +
                ", courseName='" + courseName + '\'' +
                ", durationWeeks=" + durationWeeks +
                '}';
    }
}

