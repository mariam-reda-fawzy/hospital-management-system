package people;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String phoneNumber;
    private String address;
    private LocalDate dateOfBirth;
    private static int nextId = 1;

    private String emergencyContactName;
    private String emergencyContactNumber;

    private ArrayList<String> medicalHistory; // bardo change law fe 7aga
    private ArrayList<String> appointments; // change variable to list of appointments
    private ArrayList<String> invoices; // nafs elkalam

    public Patient(String name, String phoneNumber,
                   String address, LocalDate dateOfBirth,
                   String emergencyContactName,
                   String emergencyContactNumber) {

        setName(name);
        setPhoneNumber(phoneNumber);
        setAddress(address);
        setDateOfBirth(dateOfBirth);
        setEmergencyContactName(emergencyContactName);
        setEmergencyContactNumber(emergencyContactNumber);
        this.id = generateId();
    }

    private static String generateId() {
        return String.format("P%04d", nextId++);
    }

    /** After loading saved patients, continue numbering after the highest saved ID (no duplicate IDs). */
    public static void continueNumberingAfter(java.util.Collection<Patient> existing) {
        for (Patient p : existing) {
            nextId = Math.max(nextId, IdNumbers.suffix(p.getId()) + 1);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!Validations.isValidName(name)) {
            throw new IllegalArgumentException("Invalid name.");
        }
        this.name = name.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (!Validations.isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (!Validations.isValidAddress(address)) {
            throw new IllegalArgumentException("Invalid address. Use letters and numbers only.");
        }
        this.address = address.trim();
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (!Validations.isValidDateOfBirth(dateOfBirth)) {
            throw new IllegalArgumentException("Invalid date of birth.");
        }

        this.dateOfBirth = dateOfBirth;
    }

    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        if (!Validations.isValidName(emergencyContactName))
        {
            throw new IllegalArgumentException("Invalid name.");
        }
        this.emergencyContactName = emergencyContactName.trim();
    }

    public String getEmergencyContactNumber() {
        return emergencyContactNumber;
    }

    public void setEmergencyContactNumber(String emergencyContactNumber) {
        if (!Validations.isValidPhone(emergencyContactNumber))
        {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        this.emergencyContactNumber = emergencyContactNumber.trim();
    }
}
