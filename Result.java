import java.time.LocalDateTime;

public class Result {
    private int resultId;
    private int studentId;
    private int courseId;
    private int questionCount;
    private int correctCount;
    private int scorePercent;
    private LocalDateTime takenOn;

    public Result() {
    }

    public Result(int resultId, int studentId, int courseId, int questionCount,
                  int correctCount, int scorePercent, LocalDateTime takenOn) {
        this.resultId = resultId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.questionCount = questionCount;
        this.correctCount = correctCount;
        this.scorePercent = scorePercent;
        this.takenOn = takenOn;
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }

    public int getScorePercent() {
        return scorePercent;
    }

    public void setScorePercent(int scorePercent) {
        this.scorePercent = scorePercent;
    }

    public LocalDateTime getTakenOn() {
        return takenOn;
    }

    public void setTakenOn(LocalDateTime takenOn) {
        this.takenOn = takenOn;
    }

    @Override
    public String toString() {
        return "Result{" +
                "resultId=" + resultId +
                ", studentId=" + studentId +
                ", courseId=" + courseId +
                ", questionCount=" + questionCount +
                ", correctCount=" + correctCount +
                ", scorePercent=" + scorePercent +
                ", takenOn=" + takenOn +
                '}';
    }
}

