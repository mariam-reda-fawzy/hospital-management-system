
package mariam;

import java.io.Serializable;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;

    private static int nextId = 1;

    private static String generateId() {
        return String.format("D%03d", nextId++);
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
