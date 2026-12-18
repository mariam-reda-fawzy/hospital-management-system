package Appointment.model;

import Appointment.state.AppointmentState;
import Appointment.state.AppointmentStateFactory;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
    private final AppointmentPriority priority;

    public Appointment(String id, String patientId, String doctorId, String departmentId,
                       LocalDate date, LocalTime startTime, LocalTime endTime,
                       AppointmentPriority priority) {
        this.id = requireId(id, "APT", "Appointment ID");
        this.patientId = requireId(patientId, "PAT", "Patient ID");
        this.doctorId = requireId(doctorId, "DOC", "Doctor ID");
        this.departmentId = requireId(departmentId, "DEP", "Department ID");
        validateDateAndTime(date, startTime, endTime);
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = Objects.requireNonNull(priority, "Appointment priority is required.");
        this.status = AppointmentStatus.BOOKED;
    }

    private static String requireId(String value, String prefix, String field) {
        if (value == null || !value.matches(prefix + "-[1-9][0-9]*"))
            throw new IllegalArgumentException(field + " must follow " + prefix + "-number format.");
        return value;
    }

    private static void validateDateAndTime(LocalDate date, LocalTime start, LocalTime end) {
        Objects.requireNonNull(date, "Appointment date is required.");
        Objects.requireNonNull(start, "Appointment start time is required.");
        Objects.requireNonNull(end, "Appointment end time is required.");
        if (!end.isAfter(start))
            throw new IllegalArgumentException("Appointment end time must be after start time.");
    }

    public void reschedule(LocalDate newDate, LocalTime newStart, LocalTime newEnd) {
        if (status != AppointmentStatus.BOOKED)
            throw new IllegalStateException("Only booked appointments can be rescheduled. Cancel or contact reception after check-in.");
        validateDateAndTime(newDate, newStart, newEnd);
        this.date = newDate;
        this.startTime = newStart;
        this.endTime = newEnd;
        this.status = AppointmentStatus.BOOKED;
    }

    public void changeStatus(AppointmentStatus next) {
        Objects.requireNonNull(next, "Appointment status is required.");
        AppointmentState currentState = AppointmentStateFactory.from(status);
        if (!currentState.canTransitionTo(next))
            throw new IllegalStateException("Invalid appointment transition: " + status + " -> " + next);
        status = next;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getDepartmentId() { return departmentId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public AppointmentStatus getStatus() { return status; }
    public AppointmentPriority getPriority() { return priority; }

    @Override public String toString() {
        return id + " | patient=" + patientId + " | doctor=" + doctorId
                + " | department=" + departmentId + " | " + date + " "
                + startTime + "-" + endTime + " | priority=" + priority
                + " | status=" + status;
    }
}
