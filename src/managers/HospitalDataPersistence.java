package managers;

import people.Patient;
import people.Doctor;
import people.Department;

import java.util.ArrayList;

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
}