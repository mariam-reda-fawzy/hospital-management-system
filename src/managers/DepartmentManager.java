
package managers;

import people.Department;
import people.Validations;

import java.util.ArrayList;

public class DepartmentManager {
    private ArrayList<Department> departments;
    private static DepartmentManager instance;

    private DepartmentManager() {
        departments = new ArrayList<>();
    }

    public static DepartmentManager getInstance() {
        if (instance == null) {
            instance = new DepartmentManager();
        }
        return instance;
    }

    public ArrayList<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }

    public void setDepartments(ArrayList<Department> departments) {
        if (departments == null) {
            throw new IllegalArgumentException("Department list can't be null.");
        }

        this.departments = new ArrayList<>(departments);
        Department.continueNumberingAfter(this.departments);
    }

    public void addDepartment(Department d) {

        if (d == null) {
            throw new IllegalArgumentException(
                    "Department can't be null."
            );
        }

        for (Department department : departments) {
            if (department.getName().equalsIgnoreCase(d.getName())) {
                throw new IllegalArgumentException(
                        "Department already exists."
                );
            }
        }
        departments.add(d);
    }

    public Department searchDepartmentById(String id) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid department ID."
            );
        }
        for (Department d : departments) {
            if (d.getId().equalsIgnoreCase(id)) {
                return d;
            }
        }
        return null;
    }

    public Department searchDepartmentByName(String name) {
        if (!Validations.isValidName(name)) {
            throw new IllegalArgumentException(
                    "Department name can't be empty or not have letters."
            );
        }
        for (Department d : departments) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                return d;
            }
        }

        return null;
    }

    public void editDepartmentName(String id, String newName) {
        Department d = searchDepartmentById(id);
        if (d == null) {
            throw new IllegalArgumentException(
                    "Department not found."
            );
        }
        for (Department department : departments) {
            if (department != d && department.getName().equalsIgnoreCase(newName.trim())) {
                throw new IllegalArgumentException(
                        "Department name already exists."
                );
            }
        }
        d.setName(newName);
    }


    public void removeDepartment(String id) {
        Department d = searchDepartmentById(id);

        if (d == null) {
            throw new IllegalArgumentException(
                    "Department not found."
            );
        }
        departments.remove(d);
    }

    // Get department count
    public int getDepartmentCount() {
        return departments.size();
    }
}
