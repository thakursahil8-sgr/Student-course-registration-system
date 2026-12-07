/**
 * ABSTRACT CLASS: common data (id, name) for any person in the system.
 * Student extends this class. We cannot create a Person object directly.
 *
 * ENCAPSULATION: fields are private, access is only through getters.
 */
public abstract class Person {

    private final String id;
    private String name;

    // CONSTRUCTOR
    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireText(name, "Name");
    }

    // Abstract methods: every subclass MUST give its own implementation
    public abstract String getRole();

    public abstract void display();

    @Override
    public String toString() {
        return getRole() + ": " + id + " - " + name;
    }
}
