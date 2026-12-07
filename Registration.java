/**
 * One registration = one student registered in one course.
 */
public class Registration implements Saveable {

    private final String studentId;
    private final String courseCode;

    public Registration(String studentId, String courseCode) {
        this.studentId = studentId;
        this.courseCode = courseCode;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public String toString() {
        return studentId + " -> " + courseCode;
    }

    // Format: studentId,courseCode
    @Override
    public String toCSV() {
        return studentId + "," + courseCode;
    }
}
