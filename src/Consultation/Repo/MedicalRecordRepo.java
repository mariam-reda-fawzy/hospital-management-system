package Consultation.Repo;


import Consultation.Model.MedicalRecord;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class MedicalRecordRepo implements MedicalRecordRepository {
    private final ObjectFileStore<MedicalRecord> store;

    public MedicalRecordRepo(Path p) {
        store = new ObjectFileStore<>(p);
    }

    public synchronized Optional<MedicalRecord> findByPatientId(String id) throws IOException {
        return store.readAll().stream().filter(r -> r.getPatientId().equals(id)).findFirst();
    }

    public synchronized void save(MedicalRecord r) throws IOException {
        List<MedicalRecord> a = store.readAll();
        a.removeIf(x -> x.getPatientId().equals(r.getPatientId()));
        a.add(r);
        store.writeAll(a);
    }
}
