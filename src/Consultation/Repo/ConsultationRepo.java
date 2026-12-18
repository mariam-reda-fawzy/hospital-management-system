package Consultation.Repo;

import Consultation.Model.Consultation;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ConsultationRepo {
    void save(Consultation c) throws IOException;
    Optional<Consultation> findById(String id) throws IOException;
    List<Consultation> findByPatientId(String patientId) throws IOException;
}

