/**
 * Small helper class with static validation methods.
 * Constructors of Student and Course use these to reject bad data
 * by throwing IllegalArgumentException.
 */
public class Validator {

    private Validator() {
        // utility class, no objects needed
    }

    /** Text must not be empty and must not contain ',' or ';' (they are used in CSV files). */
    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        String v = value.trim();
        if (v.contains(",") || v.contains(";")) {
            throw new IllegalArgumentException(field + " cannot contain ',' or ';'.");
        }
        return v;
    }

    /** Number must lie between min and max (both included). */
    public static int requireRange(int value, int min, int max, String field) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(field + " must be between " + min + " and " + max + ".");
        }
        return value;
    }
}
