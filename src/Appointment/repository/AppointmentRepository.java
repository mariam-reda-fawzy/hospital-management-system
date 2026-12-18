package Appointment.repository;

import Appointment.Ids.IdGenerator;
import Appointment.model.Appointment;
import Appointment.model.AppointmentStatus;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class AppointmentRepository {
    private final Path file;
    private final Map<String, Appointment> appointments = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public AppointmentRepository(String filePath) throws IOException {
        this(filePath, new IdGenerator("data/id-sequences.properties"));
    }

    public AppointmentRepository(String filePath, IdGenerator idGenerator) throws IOException {
        this.idGenerator = Objects.requireNonNull(idGenerator, "ID generator is required.");
        this.file = Paths.get(Objects.requireNonNull(filePath, "Appointment data path is required."));
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) return;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object data = in.readObject();
            if (!(data instanceof Map)) throw new IOException("Appointment data file has an unexpected format.");
            Map<?, ?> loaded = (Map<?, ?>) data;
            for (Map.Entry<?, ?> entry : loaded.entrySet()) {
                if (!(entry.getKey() instanceof String) || !(entry.getValue() instanceof Appointment))
                    throw new IOException("Appointment data file contains invalid records.");
                Appointment appointment = (Appointment) entry.getValue();
                if (!entry.getKey().equals(appointment.getId()))
                    throw new IOException("Appointment map key does not match appointment ID.");
                if (appointments.put(appointment.getId(), appointment) != null)
                    throw new IOException("Duplicate appointment ID in saved data: " + appointment.getId());
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Could not read appointment data file.", e);
        }
        int max = 0;
        for (String id : appointments.keySet()) max = Math.max(max, IdGenerator.numericSuffix(id, "APT"));
        if (max == Integer.MAX_VALUE) throw new IOException("Appointment ID sequence exhausted.");
        idGenerator.ensureNextAtLeast("APT", max + 1);
    }

    public synchronized void save(Appointment appointment) throws IOException {
        Objects.requireNonNull(appointment, "Appointment is required.");
        Appointment existing = appointments.get(appointment.getId());
        if (existing != null && existing != appointment)
            throw new IOException("Duplicate appointment ID rejected: " + appointment.getId());
        appointments.put(appointment.getId(), appointment);
        persist();
    }

    public synchronized Appointment findById(String id) { return id == null ? null : appointments.get(id); }
    public synchronized boolean exists(String id) { return id != null && appointments.containsKey(id); }
    public synchronized List<Appointment> findAll() { return new ArrayList<>(appointments.values()); }

    public synchronized boolean hasConflict(String doctorId, LocalDate date, LocalTime start,
                                            LocalTime end, String exceptAppointmentId) {
        Objects.requireNonNull(doctorId, "Doctor ID is required.");
        Objects.requireNonNull(date, "Date is required.");
        Objects.requireNonNull(start, "Start time is required.");
        Objects.requireNonNull(end, "End time is required.");
        if (!end.isAfter(start)) throw new IllegalArgumentException("Invalid time range.");
        for (Appointment a : appointments.values()) {
            if (a.getDoctorId().equals(doctorId) && a.getDate().equals(date)
                    && a.getStatus() != AppointmentStatus.CANCELLED
                    && a.getStatus() != AppointmentStatus.NO_SHOW
                    && !a.getId().equals(exceptAppointmentId)
                    && a.getStartTime().isBefore(end) && start.isBefore(a.getEndTime())) return true;
        }
        return false;
    }

    private void persist() throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE))) {
            out.writeObject(appointments);
        }
        try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
