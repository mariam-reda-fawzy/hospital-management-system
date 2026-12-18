package managers;

import people.Patient;

import java.time.LocalDate;
import java.util.ArrayList;

public class PatientManager {
    private ArrayList<Patient> patients;
    private static PatientManager instance;

    private PatientManager() {
        this.patients = new ArrayList<>();
    }

    public static PatientManager getInstance() {
        if (instance == null) {
            instance = new PatientManager();
        }
        return instance;
    }


    public ArrayList<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public void setPatients(ArrayList<Patient> patients) {
        if (patients == null) {
            throw new IllegalArgumentException("Patient list can't be null.");
        }

        this.patients = new ArrayList<>(patients);
        Patient.continueNumberingAfter(this.patients);
    }

    public int getPatientCount ()
    {
        return patients.size();
    }

    public void addPatient (Patient p)
    {
        if (p==null)
        {
            throw new IllegalArgumentException("Patient can't be null.");
        }
        for (Patient patient : patients)
        {
            if (patient.getPhoneNumber().equals(p.getPhoneNumber()))
            {
                throw new IllegalArgumentException("Phone number already exists.");
            }
        }
        patients.add(p);
    }

    public void removePatient (Patient p)
    {
        if (p==null)
        {
            throw new IllegalArgumentException("Patient can't be null.");
        }
        if (!patients.remove(p)) {
            throw new IllegalArgumentException("Patient not found.");
        }
    }

    public Patient searchPatientById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid patient ID.");
        }

        for (Patient p : patients) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Patient> searchPatientByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name can't be empty.");
        }
        name = name.trim().toLowerCase();
        ArrayList<Patient> results = new ArrayList<>();
        for (Patient p : patients) {
            if (p.getName().toLowerCase().contains(name)) {
                results.add(p);
            }
        }
        return results;
    }

    public Patient searchPatientByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number can't be empty.");
        }
        phone = phone.trim();
        for (Patient p : patients) {
            if (p.getPhoneNumber().equals(phone)) {
                return p;
            }
        }
        return null;
    }

    public void editPatientName(String id, String newName) {
        Patient p = searchPatientById(id);
        if (p == null) {
            throw new IllegalArgumentException("Patient not found.");
        }
        p.setName(newName);
    }

    public void editPatientPhone(String id, String newPhone) {
        Patient p = searchPatientById(id);
        if (p == null) {
            throw new IllegalArgumentException("Patient not found.");
        }
        newPhone = newPhone.trim();
        for (Patient patient : patients) {
            if (patient != p && patient.getPhoneNumber().equals(newPhone)) {
                throw new IllegalArgumentException("Phone number already exists.");
            }
        }
        p.setPhoneNumber(newPhone);
    }

    public void editPatientAddress(String id, String newAddress) {
        Patient p = searchPatientById(id);

        if (p == null) {
            throw new IllegalArgumentException("Patient not found.");
        }

        p.setAddress(newAddress);
    }

    public void editPatientDOB(String id, LocalDate newDOB) {
        Patient p = searchPatientById(id);

        if (p == null) {
            throw new IllegalArgumentException("Patient not found.");
        }
        p.setDateOfBirth(newDOB);
    }

    // view medical history method later
    // view appointments method later
    // view invoices method later






}
