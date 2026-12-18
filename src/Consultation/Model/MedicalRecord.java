package Consultation.Model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecord implements Serializable {
    private final String patientId;
    private final List<String> consultationIds = new ArrayList<>();

    public MedicalRecord(String patientId) {
        if(patientId==null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Patient ID!!!");
        this.patientId = patientId;
    }

    public void addConsultation(String id) {
        if(id==null || id.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Consultation.Consultation.Model.Consultation ID!!!");
        if (!consultationIds.contains(id)) consultationIds.add(id);
    }

    public String getPatientId() {
        return patientId;
    }

    public List<String> getConsultationIds() {
        return List.copyOf(consultationIds);
    }
}
