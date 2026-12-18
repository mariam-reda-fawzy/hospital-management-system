package Appointment.integration;

import mariam.PatientManager;

public class PatientManagerAdapter implements PatientValidator {
    private final PatientManager patientManager;

    public PatientManagerAdapter(PatientManager patientManager) {
        if (patientManager == null)
            throw new IllegalArgumentException("PatientManager cannot be null.");

        this.patientManager = patientManager;
    }

    @Override
    public boolean isRegisteredPatient(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return false;
        }
        return patientManager.searchPatientById(patientId) != null;
    }
}