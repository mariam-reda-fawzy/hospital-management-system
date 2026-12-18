
package people;

import java.io.Serializable;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;

    private static int nextId = 1;

    private static String generateId() {
        return String.format("D%03d", nextId++);
    }

    /** After loading saved departments, continue numbering after the highest saved ID (no duplicate IDs). */
    public static void continueNumberingAfter(java.util.Collection<Department> existing) {
        for (Department d : existing) {
            nextId = Math.max(nextId, IdNumbers.suffix(d.getId()) + 1);
        }
    }

    // Constructor
    public Department(String name) {
        setName(name);
        this.id = generateId();
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }


    // Setters
    public void setName(String name) {
        if (!Validations.isValidName(name)) {
            throw new IllegalArgumentException(
                    "Department name can't be empty."
            );
        }

        this.name = name.trim();
    }


    // Display department information
    @Override
    public String toString() {
        return "Department ID: " + id + "\nName: " + name;
    }
}
