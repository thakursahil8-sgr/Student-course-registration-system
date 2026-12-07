/**
 * A course in the catalogue: code, name, credits, optional prerequisite
 * and maximum capacity. Also keeps count of currently enrolled students.
 */
public class Course implements Saveable {

    private final String code;
    private String name;
    private int credits;
    private final String prerequisite; // "" means no prerequisite
    private int capacity;
    private int enrolled = 0;

    // CONSTRUCTOR with validation
    public Course(String code, String name, int credits, String prerequisite, int capacity) {
        this.code = Validator.requireText(code, "Course code").toUpperCase();
        this.name = Validator.requireText(name, "Course name");
        this.credits = Validator.requireRange(credits, 1, 10, "Credits");
        if (prerequisite == null || prerequisite.trim().isEmpty()) {
            this.prerequisite = "";
        } else {
            this.prerequisite = Validator.requireText(prerequisite, "Prerequisite").toUpperCase();
        }
        this.capacity = Validator.requireRange(capacity, 1, 500, "Capacity");
    }

    // ---------- getters ----------
    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public String getPrerequisite() {
        return prerequisite;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getEnrolled() {
        return enrolled;
    }

    public int getAvailableSeats() {
        return capacity - enrolled;
    }

    // ---------- helper methods ----------
    public boolean hasPrerequisite() {
        return !prerequisite.isEmpty();
    }

    public boolean hasSeat() {
        return enrolled < capacity;
    }

    public void enroll() {
        enrolled++;
    }

    public void unenroll() {
        if (enrolled > 0) {
            enrolled--;
        }
    }

    public void display() {
        System.out.printf("%-8s %-28s %-8d %-8s %d/%d%n", code, name, credits,
                hasPrerequisite() ? prerequisite : "-", enrolled, capacity);
    }

    @Override
    public String toString() {
        return code + " - " + name + " (" + credits + " credits)";
    }

    // Format: code,name,credits,prerequisite,capacity
    @Override
    public String toCSV() {
        return code + "," + name + "," + credits + "," + prerequisite + "," + capacity;
    }
}
