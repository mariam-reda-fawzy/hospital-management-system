package Consultation.Repo;

import Consultation.Model.Prescription;

import java.io.IOException;
import java.util.List;

public interface PrescriptionRepository {
    void save(Prescription p) throws IOException;

    List<Prescription> findByConsultationId(String consultationId) throws IOException;
}