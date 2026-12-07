import java.util.ArrayList;

/**
 * Student IS-A Person (INHERITANCE) and CAN-BE saved (INTERFACE Saveable).
 * Keeps the list of completed courses and currently registered courses.
 */
public class Student extends Person implements Saveable {

    private String department;
    private int semester;
    private final ArrayList<String> completedCourses = new ArrayList<>();
    private final ArrayList<String> registeredCourses = new ArrayList<>();

    // CONSTRUCTOR with validation
    public Student(String id, String name, String department, int semester) {
        super(Validator.requireText(id, "Student ID").toUpperCase(),
              Validator.requireText(name, "Name"));
        this.department = Validator.requireText(department, "Department");
        this.semester = Validator.requireRange(semester, 1, 8, "Semester");
    }

    //  getters 
    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public ArrayList<String> getCompletedCourses() {
        return new ArrayList<>(completedCourses); // copy, so outside code cannot change our list
    }

    public ArrayList<String> getRegisteredCourses() {
        return new ArrayList<>(registeredCourses);
    }

    //  course related methods 
    public boolean hasCompleted(String courseCode) {
        return completedCourses.contains(courseCode);
    }

    public boolean isRegisteredIn(String courseCode) {
        return registeredCourses.contains(courseCode);
    }

    public void markCompleted(String courseCode) {
        if (!completedCourses.contains(courseCode)) {
            completedCourses.add(courseCode);
        }
    }

    public void addRegisteredCourse(String courseCode) {
        if (!registeredCourses.contains(courseCode)) {
            registeredCourses.add(courseCode);
        }
    }

    public void removeRegisteredCourse(String courseCode) {
        registeredCourses.remove(courseCode);
    }

    //  METHOD OVERRIDING (runtime polymorphism)
    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public void display() {
        System.out.printf("%-10s %-20s %-12s %d%n", getId(), getName(), department, semester);
    }

    // ---------- INTERFACE method ----------
    // Format: id,name,department,semester,completed1;completed2
    @Override
    public String toCSV() {
        return getId() + "," + getName() + "," + department + "," + semester + ","
                + String.join(";", completedCourses);
    }
}
