package gui.integration;

import Appointment.integration.PatientManagerAdapter;
import Appointment.integration.PatientValidator;
import managers.PatientManager;

/**
 * Adapter over the appointment module's own {@link PatientManagerAdapter}: translates the
 * appointment module's "PAT-7" IDs into the people module's "P0007" before the lookup.
 */
public class BridgedPatientValidator implements PatientValidator {

    private final PatientManagerAdapter inner;

    public BridgedPatientValidator(PatientManager patients) {
        this.inner = new PatientManagerAdapter(patients);
    }

    @Override
    public boolean isRegisteredPatient(String patientId) {
        return patientId != null && inner.isRegisteredPatient(IdBridge.toPeoplePatient(patientId));
    }
}
