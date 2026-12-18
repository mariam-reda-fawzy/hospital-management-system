package Consultation.Repo;

import Consultation.Model.Consultation;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class FileConsultationRepo implements ConsultationRepo {
    private final ObjectFileStore<Consultation> store;

    public FileConsultationRepo(Path path) {
        store = new ObjectFileStore<>(path);
    }

    public synchronized void save(Consultation c) throws IOException {
        List<Consultation> all = store.readAll();
        all.removeIf(x -> x.getId().equals(c.getId()));
        all.add(c);
        store.writeAll(all);
    }

    public synchronized Optional<Consultation> findById(String id) throws IOException {
        return store.readAll().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public synchronized List<Consultation> findByPatientId(String id) throws IOException {
        return store.readAll().stream().filter(c -> c.getPatientId().equals(id)).toList();
    }
}