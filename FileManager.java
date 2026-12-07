import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

/**
 * FILE HANDLING: saves and loads students, courses and registrations
 * as CSV files inside the "data" folder.
 *
 * Writing uses the Saveable INTERFACE, so one method can save any type of object.
 */
public class FileManager {

    private static final String DIR = "data";
    private static final String STUDENT_FILE = DIR + "/students.csv";
    private static final String COURSE_FILE = DIR + "/courses.csv";
    private static final String REGISTRATION_FILE = DIR + "/registrations.csv";

    // =====================================================
    //  SAVE
    // =====================================================
    public void save(RegistrationSystem system) throws IOException {
        new File(DIR).mkdirs(); // create the folder if it is missing
        writeFile(STUDENT_FILE, "id,name,department,semester,completed", system.getAllStudents());
        writeFile(COURSE_FILE, "code,name,credits,prerequisite,capacity", system.getAllCourses());
        writeFile(REGISTRATION_FILE, "studentId,courseCode", system.getAllRegistrations());
    }

    private void writeFile(String path, String header, Collection<? extends Saveable> items) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            out.write(header);
            out.newLine();
            for (Saveable item : items) { // runtime polymorphism: each object gives its own CSV line
                out.write(item.toCSV());
                out.newLine();
            }
        }
    }

    // =====================================================
    //  LOAD (order matters: courses -> students -> registrations)
    // =====================================================
    public void load(RegistrationSystem system) {
        loadCourses(system);
        loadStudents(system);
        loadRegistrations(system);
    }

    private void loadCourses(RegistrationSystem system) {
        for (String[] row : readRows(COURSE_FILE)) {
            try {
                if (row.length < 5) {
                    throw new IllegalArgumentException("not enough fields");
                }
                Course c = new Course(row[0], row[1], Integer.parseInt(row[2].trim()), row[3],
                        Integer.parseInt(row[4].trim()));
                system.addCourse(c);
            } catch (IllegalArgumentException | RegistrationException e) {
                warn(COURSE_FILE, row, e);
            }
        }
    }

    private void loadStudents(RegistrationSystem system) {
        for (String[] row : readRows(STUDENT_FILE)) {
            try {
                if (row.length < 4) {
                    throw new IllegalArgumentException("not enough fields");
                }
                Student s = new Student(row[0], row[1], row[2], Integer.parseInt(row[3].trim()));
                if (row.length >= 5) {
                    for (String code : row[4].split(";")) {
                        if (!code.trim().isEmpty()) {
                            s.markCompleted(code.trim().toUpperCase());
                        }
                    }
                }
                system.addStudent(s);
            } catch (IllegalArgumentException | RegistrationException e) {
                warn(STUDENT_FILE, row, e);
            }
        }
    }

    private void loadRegistrations(RegistrationSystem system) {
        for (String[] row : readRows(REGISTRATION_FILE)) {
            if (row.length < 2 || !system.loadRegistration(row[0], row[1])) {
                warn(REGISTRATION_FILE, row, new IllegalArgumentException("invalid registration"));
            }
        }
    }

    /** Reads a CSV file and returns its lines (without the header) split into fields. */
    private ArrayList<String[]> readRows(String path) {
        ArrayList<String[]> rows = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return rows; // first run: no data yet
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line = in.readLine(); // skip header
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(line.split(",", -1)); // -1 keeps empty fields at the end
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read " + path + " (" + e.getMessage() + ")");
        }
        return rows;
    }

    private void warn(String file, String[] row, Exception e) {
        System.out.println("Warning: skipped bad line in " + file + ": " + String.join(",", row)
                + " (" + e.getMessage() + ")");
    }
}
