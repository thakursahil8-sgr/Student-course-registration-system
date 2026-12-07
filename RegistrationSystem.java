import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

/**
 * The "brain" of the project. Manages students, courses and registrations
 * and applies all the academic rules.
 * COLLECTIONS:
 *  - HashMap<String, Student>  : find a student quickly by ID
 *  - HashMap<String, Course>   : find a course quickly by code
 *  - ArrayList<Registration>   : list of all registrations
 * (LinkedHashMap is a HashMap that remembers insertion order, so lists print nicely.)
 */
public class RegistrationSystem {
    
    public static final int MAX_CREDITS = 20;

    private final HashMap<String, Student> students = new LinkedHashMap<>();
    private final HashMap<String, Course> courses = new LinkedHashMap<>();
    private final ArrayList<Registration> registrations = new ArrayList<>();

    // IDs and codes are stored in capital letters, so "cs101" and "CS101" are the same
    private String normalize(String text) {
        return text == null ? "" : text.trim().toUpperCase();
    }
    //  MODULE A: Student management
    public void addStudent(Student student) throws RegistrationException {
        if (students.containsKey(student.getId())) {
            throw new RegistrationException("Student ID '" + student.getId() + "' already exists.");
        }
        students.put(student.getId(), student);
    }

    public Student findStudent(String id) {
        return students.get(normalize(id));
    }

    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.printf("%-10s %-20s %-12s %s%n", "ID", "Name", "Department", "Semester");
        System.out.println("-------------------------------------------------------");
        for (Student s : students.values()) {
            s.display();
        }
    }

    public void displayRegisteredCourses(String studentId) throws RegistrationException {
        Student s = getStudentOrThrow(studentId);
        ArrayList<String> codes = s.getRegisteredCourses();
        System.out.println("Courses registered by " + s.getName() + " (" + s.getId() + "):");
        if (codes.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (String code : codes) {
            Course c = courses.get(code);
            System.out.println("  " + (c != null ? c.toString() : code));
        }
    }
    //  MODULE B: Course catalogue
    public void addCourse(Course course) throws RegistrationException {
        if (courses.containsKey(course.getCode())) {
            throw new RegistrationException("Course code '" + course.getCode() + "' already exists.");
        }
        if (course.hasPrerequisite() && !courses.containsKey(course.getPrerequisite())) {
            throw new RegistrationException("Prerequisite course '" + course.getPrerequisite()
                    + "' is not in the catalogue. Add it first.");
        }
        courses.put(course.getCode(), course);
    }

    public Course findCourse(String code) {
        return courses.get(normalize(code));
    }

    public void displayAllCourses() {
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.printf("%-8s %-28s %-8s %-8s %s%n", "Code", "Name", "Credits", "Prereq", "Seats(filled/total)");
        System.out.println("--------------------------------------------------------------------");
        for (Course c : courses.values()) {
            c.display();
        }
    }

    //  MODULE C: Registration (all 6 checks)
    public void registerStudent(String studentId, String courseCode) throws RegistrationException {
        // 1. Student validity
        Student student = findStudent(studentId);
        if (student == null) {
            throw new RegistrationException("Student with ID '" + studentId.trim() + "' does not exist.");
        }

        // 2. Course validity
        Course course = findCourse(courseCode);
        if (course == null) {
            throw new RegistrationException("Course with code '" + courseCode.trim() + "' does not exist.");
        }

        // 3. Duplicate registration
        if (student.isRegisteredIn(course.getCode())) {
            throw new RegistrationException(student.getName() + " is already registered for " + course.getCode() + ".");
        }
        if (student.hasCompleted(course.getCode())) {
            throw new RegistrationException(student.getName() + " has already completed " + course.getCode() + ".");
        }

        // 4. Prerequisite completion
        if (course.hasPrerequisite() && !student.hasCompleted(course.getPrerequisite())) {
            throw new RegistrationException("Prerequisite not completed. " + course.getCode()
                    + " needs " + course.getPrerequisite() + ".");
        }

        // 5. Credit limit
        int total = getTotalCredits(student);
        if (total + course.getCredits() > MAX_CREDITS) {
            throw new RegistrationException("Credit limit exceeded. Current credits: " + total
                    + ", course credits: " + course.getCredits() + ", limit: " + MAX_CREDITS + ".");
        }

        // 6. Course capacity
        if (!course.hasSeat()) {
            throw new RegistrationException("Course " + course.getCode() + " is full (capacity "
                    + course.getCapacity() + ").");
        }

        // All checks passed, register
        registrations.add(new Registration(student.getId(), course.getCode()));
        student.addRegisteredCourse(course.getCode());
        course.enroll();
    }

    public void dropCourse(String studentId, String courseCode) throws RegistrationException {
        Student student = getStudentOrThrow(studentId);
        Course course = getCourseOrThrow(courseCode);
        if (!student.isRegisteredIn(course.getCode())) {
            throw new RegistrationException(student.getName() + " is not registered for " + course.getCode() + ".");
        }
        removeRegistration(student, course);
    }

    /** Marks a course as completed (needed so that prerequisites can be satisfied). */
    public void markCompleted(String studentId, String courseCode) throws RegistrationException {
        Student student = getStudentOrThrow(studentId);
        Course course = getCourseOrThrow(courseCode);
        if (student.hasCompleted(course.getCode())) {
            throw new RegistrationException(course.getCode() + " is already marked completed for " + student.getName() + ".");
        }
        if (student.isRegisteredIn(course.getCode())) {
            removeRegistration(student, course); // course is finished, so it is no longer "registered"
        }
        student.markCompleted(course.getCode());
    }

    private void removeRegistration(Student student, Course course) {
        Iterator<Registration> it = registrations.iterator();
        while (it.hasNext()) {
            Registration r = it.next();
            if (r.getStudentId().equals(student.getId()) && r.getCourseCode().equals(course.getCode())) {
                it.remove();
                break;
            }
        }
        student.removeRegisteredCourse(course.getCode());
        course.unenroll();
    }

    public int getTotalCredits(Student student) {
        int total = 0;
        for (String code : student.getRegisteredCourses()) {
            Course c = courses.get(code);
            if (c != null) {
                total += c.getCredits();
            }
        }
        return total;
    }

    public void displayStudentsInCourse(String courseCode) throws RegistrationException {
        Course course = getCourseOrThrow(courseCode);
        System.out.println("Students registered in " + course + ":");
        boolean found = false;
        for (Registration r : registrations) {
            if (r.getCourseCode().equals(course.getCode())) {
                Student s = students.get(r.getStudentId());
                System.out.println("  " + (s != null ? s.getId() + " - " + s.getName() : r.getStudentId()));
                found = true;
            }
        }
        if (!found) {
            System.out.println("  (none)");
        }
    }
    //  MODULE D: Academic summary
    public void displayAcademicSummary(String studentId) throws RegistrationException {
        Student s = getStudentOrThrow(studentId);
        int total = getTotalCredits(s);

        System.out.println("\n========== ACADEMIC SUMMARY ==========");
        System.out.println("Student ID : " + s.getId());
        System.out.println("Name       : " + s.getName());
        System.out.println("Department : " + s.getDepartment());
        System.out.println("Semester   : " + s.getSemester());

        System.out.println("\nRegistered Courses:");
        ArrayList<String> codes = s.getRegisteredCourses();
        if (codes.isEmpty()) {
            System.out.println("  (none)");
        } else {
            System.out.printf("  %-8s %-28s %s%n", "Code", "Name", "Credits");
            for (String code : codes) {
                Course c = courses.get(code);
                if (c != null) {
                    System.out.printf("  %-8s %-28s %d%n", c.getCode(), c.getName(), c.getCredits());
                }
            }
        }

        ArrayList<String> done = s.getCompletedCourses();
        System.out.println("\nTotal Registered Credits    : " + total);
        System.out.println("Remaining Credit Allowance  : " + (MAX_CREDITS - total));
        System.out.println("Completed Courses           : " + (done.isEmpty() ? "(none)" : String.join(", ", done)));
        System.out.println("======================================");
    }
    //  Used by FileManager
    public Collection<Student> getAllStudents() {
        return students.values();
    }
    public Collection<Course> getAllCourses() {
        return courses.values();
    }
    public Collection<Registration> getAllRegistrations() {
        return registrations;
    }
    /** Used while loading from file: restores a registration without re-running the rules. */
    public boolean loadRegistration(String studentId, String courseCode) {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        if (s == null || c == null || s.isRegisteredIn(c.getCode())) {
            return false;
        }
        registrations.add(new Registration(s.getId(), c.getCode()));
        s.addRegisteredCourse(c.getCode());
        c.enroll();
        return true;
    }

    //  private helpers 
    private Student getStudentOrThrow(String id) throws RegistrationException {
        Student s = findStudent(id);
        if (s == null) {
            throw new RegistrationException("Student with ID '" + id.trim() + "' does not exist.");
        }
        return s;
    }

    private Course getCourseOrThrow(String code) throws RegistrationException {
        Course c = findCourse(code);
        if (c == null) {
            throw new RegistrationException("Course with code '" + code.trim() + "' does not exist.");
        }
        return c;
    }
}
