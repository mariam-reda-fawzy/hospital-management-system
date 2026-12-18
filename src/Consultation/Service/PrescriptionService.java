package Consultation.Service;

import Consultation.Model.*;
import Consultation.Repo.*;
import java.io.IOException;
import java.util.*;

public class PrescriptionService {
    private final ConsultationRepo consultations;
    private final PrescriptionRepository prescriptions;

    public PrescriptionService(ConsultationRepo c, PrescriptionRepository p) {
        consultations = Objects.requireNonNull(c);
        prescriptions = Objects.requireNonNull(p);
    }

    public Prescription createPrescription(String id, String consultationId, List<PrescriptionItem> items) throws IOException {
        Consultation c = consultations.findById(consultationId).orElseThrow(() -> new NoSuchElementException("Consultation not found!!!"));
        if (c.getStatus() != ConsultationStatus.IN_PROGRESS)
            throw new IllegalStateException("Prescription can only be created during an active consultation!!!");
        Prescription p = new Prescription(c.getDoctorId(), c.getPatientId(), consultationId, id, items);
        prescriptions.save(p);
        return p;
    }

    public List<Prescription> getForConsultation(String consultationId) throws IOException {
        return prescriptions.findByConsultationId(consultationId);
    }
}
