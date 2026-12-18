package Consultation.Model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Prescription implements Serializable{
    private final String id, consultationId, patientId, doctorId;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<PrescriptionItem> items;
    private PrescriptionStatus status = PrescriptionStatus.PENDING;

    public Prescription(String doctorId, String patientId, String consultationId, String id, List<PrescriptionItem> items) {
        if(id==null || id.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Consultation.Consultation.Model.Consultation ID!!!");

        if(patientId==null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Patient ID!!!");

        if(doctorId==null || doctorId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Doctor ID!!!");

        if(consultationId==null || consultationId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Consultation.Consultation.Model.Consultation ID!!!");

        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.consultationId = consultationId;
        this.items = List.copyOf(items);
    }

    public void updateStatus(PrescriptionStatus status) {
        if (status == null)
            throw new IllegalArgumentException("Status is required!!!");
        this.status = status;
    }

    public String getId() {
        return id;
    }
    public String getConsultationId() {
        return consultationId;
    }
    public String getPatientId() {
        return patientId;
    }
    public String getDoctorId() {
        return doctorId;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public List<PrescriptionItem> getItems() {
        return items;
    }
    public PrescriptionStatus getStatus() {
        return status;
    }
}
