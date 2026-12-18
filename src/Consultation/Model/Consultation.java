package Consultation.Model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Consultation implements Serializable{
    private final String id, patientId, doctorId, appointmentId;
    private final LocalDateTime createdAt;
    private String symptoms, diagnosis, clinicalNotes;
    private VitalSigns vitalSigns;
    private ConsultationStatus status;

    public Consultation(String id, String patientId, String doctorId, String appointmentId,  String symptoms, VitalSigns vitalSigns) {
        if(id==null || id.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Consultation.Consultation.Model.Consultation ID!!!");

        if(patientId==null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Patient ID!!!");

        if(doctorId==null || doctorId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Doctor ID!!!");

        if(appointmentId==null || appointmentId.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Appointment ID!!!");

        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.createdAt = LocalDateTime.now();
        this.status = ConsultationStatus.IN_PROGRESS;
        this.diagnosis = "";
        this.clinicalNotes = "";
        setSymptoms(symptoms);
        setVitalSigns(vitalSigns);
    }

    public void setSymptoms(String symptoms) {
        if(symptoms==null || symptoms.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Symptoms!!!");
        this.symptoms = symptoms;
    }

    public void setVitalSigns(VitalSigns vitalSigns) {
        if (vitalSigns == null)
            throw new IllegalArgumentException("Invalid Vital signs!!!");
        this.vitalSigns = vitalSigns;
    }
    public void setClinicalNotes(String clinicalNotes) {
        if(clinicalNotes==null || clinicalNotes.trim().isEmpty())
            this.clinicalNotes="";
        else
            this.clinicalNotes = clinicalNotes;
    }
    public void setDiagnosis(String diagnosis) {
        if(diagnosis==null || diagnosis.trim().isEmpty())
            throw new IllegalArgumentException("Invalid Diagnosis!!!");
        this.diagnosis = diagnosis;
    }

    public void complete(String diagnosis, String notes) {
        if (status == ConsultationStatus.COMPLETED)
            throw new IllegalStateException("Consultation.Consultation.Model.Consultation is already completed!!!");
        setDiagnosis(diagnosis);
        setClinicalNotes(notes);
        status = ConsultationStatus.COMPLETED;
    }

    public String getId() {
        return id;
    }
    public String getPatientId() {
        return patientId;
    }
    public String getDoctorId() {
        return doctorId;
    }
    public String getAppointmentId() {
        return appointmentId;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public String getSymptoms() {
        return symptoms;
    }
    public String getDiagnosis() {
        return diagnosis;
    }
    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public ConsultationStatus getStatus() {
        return status;
    }
    public VitalSigns getVitalSigns() {
        return vitalSigns;
    }
}
