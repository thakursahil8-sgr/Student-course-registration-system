import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point. Only handles the menu and user input.
 * All the real work is done by RegistrationSystem and FileManager.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final RegistrationSystem system = new RegistrationSystem();
    private static final FileManager fileManager = new FileManager();

    public static void main(String[] args) {
        fileManager.load(system); // data is loaded when the program starts
        System.out.println("Data loaded: " + system.getAllStudents().size() + " students, "
                + system.getAllCourses().size() + " courses, "
                + system.getAllRegistrations().size() + " registrations.");

        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice: ");
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: viewSearchStudents(); break;
                    case 3: addCourse(); break;
                    case 4: viewSearchCourses(); break;
                    case 5: registerStudent(); break;
                    case 6: viewSummary(); break;
                    case 7: viewStudentsInCourse(); break;
                    case 8: dropCourse(); break;
                    case 9: markCompleted(); break;
                    case 10: saveData(true); break;
                    case 0:
                        saveData(false);
                        System.out.println("Data saved. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from the menu.");
                }
            }
        } catch (NoSuchElementException e) {
            // input stream ended (for example Ctrl+D): save and exit politely
            saveData(false);
            System.out.println("\nInput ended. Data saved. Goodbye!");
        }
    }

    // =====================================================
    //  Menu
    // =====================================================
    private static void printMenu() {
        System.out.println("\n=====================================");
        System.out.println(" STUDENT COURSE REGISTRATION SYSTEM");
        System.out.println("=====================================");
        System.out.println(" 1. Add Student");
        System.out.println(" 2. View/Search Students");
        System.out.println(" 3. Add Course");
        System.out.println(" 4. View/Search Courses");
        System.out.println(" 5. Register Student for Course");
        System.out.println(" 6. View Student Academic Summary");
        System.out.println(" 7. View Students Registered in a Course");
        System.out.println(" 8. Drop Course");
        System.out.println(" 9. Mark Course as Completed");
        System.out.println("10. Save Data");
        System.out.println(" 0. Save and Exit");
    }

    // =====================================================
    //  Menu actions
    // =====================================================
    private static void addStudent() {
        String id = readLine("Enter Student ID: ");
        String name = readLine("Enter Name: ");
        String dept = readLine("Enter Department: ");
        int sem = readInt("Enter Semester (1-8): ");
        try {
            system.addStudent(new Student(id, name, dept, sem));
            System.out.println("Student added successfully.");
            saveData(false);
        } catch (IllegalArgumentException | RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewSearchStudents() {
        System.out.println("  1. View all students");
        System.out.println("  2. Search student by ID");
        System.out.println("  3. View courses registered by a student");
        int ch = readInt("  Choose: ");
        switch (ch) {
            case 1:
                system.displayAllStudents();
                break;
            case 2:
                Student s = system.findStudent(readLine("Enter Student ID: "));
                if (s == null) {
                    System.out.println("Student not found.");
                } else {
                    System.out.printf("%-10s %-20s %-12s %s%n", "ID", "Name", "Department", "Semester");
                    s.display();
                }
                break;
            case 3:
                try {
                    system.displayRegisteredCourses(readLine("Enter Student ID: "));
                } catch (RegistrationException e) {
                    System.out.println("Error: " + e.getMessage());
                }
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void addCourse() {
        String code = readLine("Enter Course Code: ");
        String name = readLine("Enter Course Name: ");
        int credits = readInt("Enter Credits (1-10): ");
        String prereq = readLine("Enter Prerequisite Course Code (press Enter if none): ");
        int capacity = readInt("Enter Maximum Capacity: ");
        try {
            system.addCourse(new Course(code, name, credits, prereq, capacity));
            System.out.println("Course added successfully.");
            saveData(false);
        } catch (IllegalArgumentException | RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewSearchCourses() {
        System.out.println("  1. View all courses");
        System.out.println("  2. Search course by code");
        int ch = readInt("  Choose: ");
        switch (ch) {
            case 1:
                system.displayAllCourses();
                break;
            case 2:
                Course c = system.findCourse(readLine("Enter Course Code: "));
                if (c == null) {
                    System.out.println("Course not found.");
                } else {
                    System.out.printf("%-8s %-28s %-8s %-8s %s%n", "Code", "Name", "Credits", "Prereq", "Seats(filled/total)");
                    c.display();
                }
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void registerStudent() {
        String id = readLine("Enter Student ID: ");
        String code = readLine("Enter Course Code: ");
        try {
            system.registerStudent(id, code);
            System.out.println("Registration successful!");
            saveData(false);
        } catch (RegistrationException e) {
            System.out.println("Registration rejected: " + e.getMessage());
        }
    }

    private static void viewSummary() {
        try {
            system.displayAcademicSummary(readLine("Enter Student ID: "));
        } catch (RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewStudentsInCourse() {
        try {
            system.displayStudentsInCourse(readLine("Enter Course Code: "));
        } catch (RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void dropCourse() {
        String id = readLine("Enter Student ID: ");
        String code = readLine("Enter Course Code to drop: ");
        try {
            system.dropCourse(id, code);
            System.out.println("Course dropped successfully.");
            saveData(false);
        } catch (RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void markCompleted() {
        String id = readLine("Enter Student ID: ");
        String code = readLine("Enter Course Code completed: ");
        try {
            system.markCompleted(id, code);
            System.out.println("Course marked as completed.");
            saveData(false);
        } catch (RegistrationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void saveData(boolean showMessage) {
        try {
            fileManager.save(system);
            if (showMessage) {
                System.out.println("Data saved successfully in the 'data' folder.");
            }
        } catch (IOException e) {
            System.out.println("Error: could not save data (" + e.getMessage() + ")");
        }
    }

    // =====================================================
    //  Input helpers
    // =====================================================
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    /** Keeps asking until the user enters a valid whole number. */
    private static int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
