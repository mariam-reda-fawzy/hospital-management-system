package Appointment.repository;

import Appointment.model.QueueToken;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class QueueRepository {
    private final Path file;
    private final List<QueueToken> tokens = new ArrayList<>();

    public QueueRepository(String filePath) throws IOException {
        this.file = Paths.get(Objects.requireNonNull(filePath, "Queue data path is required."));
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        load();
    }

    private void load() throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) return;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object value = in.readObject();
            if (!(value instanceof List)) throw new IOException("Queue data file has an unexpected format.");
            for (Object item : (List<?>) value) {
                if (!(item instanceof QueueToken)) throw new IOException("Queue data file contains an invalid token.");
                QueueToken token = (QueueToken) item;
                for (QueueToken existing : tokens) {
                    if (existing.getAppointmentId().equals(token.getAppointmentId()))
                        throw new IOException("Duplicate queue token for appointment: " + token.getAppointmentId());
                    if (existing.getTokenNumber().equals(token.getTokenNumber()))
                        throw new IOException("Duplicate queue token number: " + token.getTokenNumber());
                }
                tokens.add(token);
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Could not read queue data file.", e);
        }
    }

    public synchronized void add(QueueToken token) throws IOException {
        Objects.requireNonNull(token, "Queue token is required.");
        if (findByAppointmentId(token.getAppointmentId()) != null)
            throw new IOException("A queue token already exists for appointment " + token.getAppointmentId());
        for (QueueToken existing : tokens)
            if (existing.getTokenNumber().equals(token.getTokenNumber()))
                throw new IOException("Duplicate queue token number: " + token.getTokenNumber());
        tokens.add(token);
        persist();
    }

    public synchronized List<QueueToken> findAll() { return new ArrayList<>(tokens); }

    public synchronized QueueToken findByAppointmentId(String id) {
        if (id == null) return null;
        for (QueueToken token : tokens)
            if (token.getAppointmentId().equals(id)) return token;
        return null;
    }

    public synchronized void update(QueueToken token) throws IOException {
        Objects.requireNonNull(token, "Queue token is required.");
        boolean found = false;
        for (QueueToken existing : tokens) {
            if (existing == token) { found = true; break; }
        }
        if (!found) throw new IOException("Cannot update a queue token that is not stored in this repository.");
        persist();
    }

    public synchronized void remove(QueueToken token) throws IOException {
        if (!tokens.remove(token)) throw new IOException("Queue token was not found during rollback.");
        persist();
    }

    private void persist() throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE))) {
            out.writeObject(tokens);
        }
        try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
