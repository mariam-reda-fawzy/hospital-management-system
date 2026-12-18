package Consultation.Repo;

import Consultation.Model.MedicalRecord;

import java.io.IOException;
import java.util.Optional;

public interface MedicalRecordRepository {
    Optional<MedicalRecord> findByPatientId(String id) throws IOException;

    void save(MedicalRecord record) throws IOException;
}