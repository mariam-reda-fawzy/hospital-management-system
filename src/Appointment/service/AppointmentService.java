package Appointment.service;

import Appointment.exception.AppointmentException;
import Appointment.integration.DoctorScheduleProvider;
import Appointment.integration.PatientValidator;
import Appointment.Ids.IdGenerator;
import Appointment.model.*;
import Appointment.repository.AppointmentRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class AppointmentService {
    private final AppointmentRepository repository;
    private final PatientValidator patients;
    private final DoctorScheduleProvider doctors;
    private final IdGenerator idGenerator;

    public AppointmentService(AppointmentRepository repository, PatientValidator patients,
                              DoctorScheduleProvider doctors, IdGenerator idGenerator) {
        this.repository = Objects.requireNonNull(repository, "Appointment repository is required.");
        this.patients = Objects.requireNonNull(patients, "Patient validator is required.");
        this.doctors = Objects.requireNonNull(doctors, "Doctor schedule provider is required.");
        this.idGenerator = Objects.requireNonNull(idGenerator, "ID generator is required.");
    }

    public Appointment book(String patientId, String doctorId, String departmentId,
                            LocalDate date, LocalTime start, LocalTime end,
                            AppointmentPriority priority) throws AppointmentException {
        synchronized (repository) {
            validateReferences(patientId, doctorId, departmentId);
            validateSchedule(doctorId, date, start, end);
            if (priority == null) throw new AppointmentException("Appointment priority is required.");
            if (repository.hasConflict(doctorId, date, start, end, null))
                throw new AppointmentException("This doctor already has an appointment in that time slot.");
            final String id;
            try { id = idGenerator.nextAppointmentId(); }
            catch (IOException e) { throw new AppointmentException("Could not reserve a unique appointment ID.", e); }
            try {
                Appointment appointment = new Appointment(id, patientId, doctorId, departmentId,
                        date, start, end, priority);
                repository.save(appointment);
                return appointment;
            } catch (IllegalArgumentException e) {
                throw new AppointmentException("Invalid appointment data: " + e.getMessage(), e);
            } catch (IOException e) {
                throw new AppointmentException("Could not save appointment data.", e);
            }
        }
    }

    public synchronized void reschedule(String appointmentId, LocalDate date,
                                        LocalTime start, LocalTime end) throws AppointmentException {
        Appointment a = requireAppointment(appointmentId);
        validateSchedule(a.getDoctorId(), date, start, end);
        if (repository.hasConflict(a.getDoctorId(), date, start, end, a.getId()))
            throw new AppointmentException("The requested time slot is occupied.");
        try { a.reschedule(date, start, end); }
        catch (IllegalArgumentException | IllegalStateException e) {
            throw new AppointmentException(e.getMessage(), e);
        }
        persist(a);
    }

    public synchronized void cancel(String appointmentId) throws AppointmentException {
        changeStatus(appointmentId, AppointmentStatus.CANCELLED);
    }

    public synchronized void changeStatus(String appointmentId, AppointmentStatus status)
            throws AppointmentException {
        Appointment a = requireAppointment(appointmentId);
        try { a.changeStatus(status); }
        catch (IllegalStateException | IllegalArgumentException e) {
            throw new AppointmentException(e.getMessage(), e);
        }
        persist(a);
    }

    public Appointment get(String id) throws AppointmentException { return requireAppointment(id); }
    public List<Appointment> getAll() { return repository.findAll(); }

    private Appointment requireAppointment(String id) throws AppointmentException {
        if (id == null || !id.matches("APT-[1-9][0-9]*"))
            throw new AppointmentException("A valid appointment ID is required (APT-number).");
        Appointment a = repository.findById(id);
        if (a == null) throw new AppointmentException("Appointment not found: " + id);
        return a;
    }

    private void validateReferences(String patientId, String doctorId, String departmentId)
            throws AppointmentException {
        if (patientId == null || !patientId.matches("PAT-[1-9][0-9]*"))
            throw new AppointmentException("Patient ID must follow PAT-number format.");
        if (!patients.isRegisteredPatient(patientId))
            throw new AppointmentException("Patient is not registered: " + patientId);
        if (doctorId == null || !doctorId.matches("DOC-[1-9][0-9]*"))
            throw new AppointmentException("Doctor ID must follow DOC-number format.");
        if (!doctors.isActiveDoctor(doctorId))
            throw new AppointmentException("Doctor does not exist or is inactive: " + doctorId);
        if (departmentId == null || !departmentId.matches("DEP-[1-9][0-9]*"))
            throw new AppointmentException("Department ID must follow DEP-number format.");
    }

    private void validateSchedule(String doctorId, LocalDate date, LocalTime start, LocalTime end)
            throws AppointmentException {
        if (date == null || start == null || end == null || !end.isAfter(start))
            throw new AppointmentException("A valid appointment date and time range are required.");
        if (date.isBefore(LocalDate.now())
                || (date.isEqual(LocalDate.now()) && start.isBefore(LocalTime.now())))
            throw new AppointmentException("Appointments cannot be booked in the past.");
        Schedule schedule = doctors.getSchedule(doctorId);
        if (schedule == null || !schedule.isWithinWorkingHours(date.getDayOfWeek(), start, end))
            throw new AppointmentException("Appointment is outside the doctor's working hours.");
    }

    private void persist(Appointment a) throws AppointmentException {
        try { repository.save(a); }
        catch (IOException e) { throw new AppointmentException("Could not save appointment data.", e); }
    }
}
