package people;

import java.time.LocalDate;

public class PatientBuilder {
    private String name;
    private String phoneNumber;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContactName;
    private String emergencyContactNumber;

    public PatientBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public PatientBuilder setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public PatientBuilder setAddress(String address) {
        this.address = address;
        return this;
    }

    public PatientBuilder setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
        return this;
    }

    public PatientBuilder setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
        return this;
    }

    public PatientBuilder setEmergencyContactNumber(String emergencyContactNumber) {
        this.emergencyContactNumber = emergencyContactNumber;
        return this;
    }

    // Build Patient object
    public Patient build() {
        return new Patient(
                name,
                phoneNumber,
                address,
                dateOfBirth,
                emergencyContactName,
                emergencyContactNumber
        );
    }
}