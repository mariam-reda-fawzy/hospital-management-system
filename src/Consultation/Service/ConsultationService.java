package Consultation.Service;

import Consultation.Model.*;
import Consultation.Repo.*;

import java.io.IOException;
import java.util.*;

public class ConsultationService {
    private final ConsultationRepo consultations;
    private final MedicalRecordRepository records;

    public ConsultationService(ConsultationRepo c, MedicalRecordRepository r) {
        consultations = Objects.requireNonNull(c);
        records = Objects.requireNonNull(r);
    }

    public Consultation openConsultation(String id, String patientId, String doctorId, String appointmentId, String symptoms, VitalSigns vitals) throws IOException {
        if (consultations.findById(id).isPresent())
            throw new IllegalArgumentException("Consultation ID already exists");
        Consultation c = new Consultation(id, patientId, doctorId, appointmentId, symptoms, vitals);
        consultations.save(c);
        MedicalRecord record = records.findByPatientId(patientId).orElseGet(() -> new MedicalRecord(patientId));
        record.addConsultation(id);
        records.save(record);
        return c;
    }

    public void completeConsultation(String id, String diagnosis, String notes) throws IOException {
        Consultation c = consultations.findById(id).orElseThrow(() -> new NoSuchElementException("Consultation not found"));
        c.complete(diagnosis, notes);
        consultations.save(c);
    }

    public List<Consultation> getPatientHistory(String patientId) throws IOException {
        return consultations.findByPatientId(patientId);
    }
}

