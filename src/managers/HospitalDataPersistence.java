package managers;

import people.Patient;
import people.Doctor;
import people.Department;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HospitalDataPersistence {

    private static final String PATIENTS_FILE = "data/patients.dat";
    private static final String DOCTORS_FILE = "data/doctors.dat";
    private static final String DEPARTMENTS_FILE = "data/departments.dat";

    public static void saveAllData() {

        FileManager.saveData(
                PatientManager.getInstance().getAllPatients(),
                PATIENTS_FILE
        );

        FileManager.saveData(
                DoctorManager.getInstance().getAllDoctors(),
                DOCTORS_FILE
        );

        FileManager.saveData(
                DepartmentManager.getInstance().getAllDepartments(),
                DEPARTMENTS_FILE
        );
    }

    @SuppressWarnings("unchecked")
    public static void loadAllData() {

        ArrayList<Patient> patients =
                (ArrayList<Patient>) FileManager.loadData(PATIENTS_FILE);

        ArrayList<Doctor> doctors =
                (ArrayList<Doctor>) FileManager.loadData(DOCTORS_FILE);

        ArrayList<Department> departments =
                (ArrayList<Department>) FileManager.loadData(DEPARTMENTS_FILE);

        if (doctors != null && departments != null) {
            linkDoctorsToDepartments(doctors, departments);
        }

        if (patients != null) {
            PatientManager.getInstance().setPatients(patients);
        }

        if (doctors != null) {
            DoctorManager.getInstance().setDoctors(doctors);
        }

        if (departments != null) {
            DepartmentManager.getInstance().setDepartments(departments);
        }
    }

    /** True if at least one of the hospital data files exists. */
    public static boolean hasSavedData() {
        return new java.io.File(PATIENTS_FILE).exists()
                || new java.io.File(DOCTORS_FILE).exists()
                || new java.io.File(DEPARTMENTS_FILE).exists();
    }

    /**
     * Doctors and departments are saved in separate files, so after loading each doctor holds
     * its own copy of its department. Point every doctor back at the loaded department with the
     * same ID, so renaming a department (or counting its doctors) still works after a restart.
     */
    private static void linkDoctorsToDepartments(ArrayList<Doctor> doctors, ArrayList<Department> departments) {
        Map<String, Department> byId = new HashMap<>();
        for (Department d : departments) {
            byId.put(d.getId(), d);
        }
        for (Doctor doctor : doctors) {
            Department own = doctor.getDepartment();
            if (own == null) {
                continue;
            }
            Department shared = byId.get(own.getId());
            if (shared == null) {
                // The department is only known through this doctor: keep it in the list too.
                departments.add(own);
                byId.put(own.getId(), own);
            } else {
                doctor.setDepartment(shared);
            }
        }
    }
}
