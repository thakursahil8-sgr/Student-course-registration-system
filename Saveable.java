/**
 * INTERFACE: any class that can be written to a CSV file implements this.
 * FileManager only depends on this interface, not on Student/Course/Registration.
 */
public interface Saveable {
    String toCSV();
}
