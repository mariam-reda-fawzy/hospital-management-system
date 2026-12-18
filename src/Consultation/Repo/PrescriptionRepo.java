package Consultation.Repo;

import Consultation.Model.Prescription;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class PrescriptionRepo implements PrescriptionRepository {
    private final ObjectFileStore<Prescription> store;

    public PrescriptionRepo(Path p) {
        store = new ObjectFileStore<>(p);
    }

    public synchronized void save(Prescription p) throws IOException {
        List<Prescription> a = store.readAll();
        a.removeIf(x -> x.getId().equals(p.getId()));
        a.add(p);
        store.writeAll(a);
    }

    public synchronized List<Prescription> findByConsultationId(String id) throws IOException {
        return store.readAll().stream().filter(p -> p.getConsultationId().equals(id)).toList();
    }
}