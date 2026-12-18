package Appointment.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class QueueToken implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String tokenNumber;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final AppointmentPriority priority;
    private final LocalDateTime checkInTime;
    private QueueStatus queueStatus;

    public QueueToken(String tokenNumber, Appointment appointment) {
        if (tokenNumber == null || !tokenNumber.matches("Q[0-9]{3,}") || tokenNumber.matches("Q0{3,}"))
            throw new IllegalArgumentException("Queue token must follow Q-number format.");
        if (Long.parseLong(tokenNumber.substring(1)) < 1)
            throw new IllegalArgumentException("Queue token number must be positive.");
        this.tokenNumber = tokenNumber;
        Objects.requireNonNull(appointment, "Appointment is required.");
        this.appointmentId = appointment.getId();
        this.patientId = appointment.getPatientId();
        this.doctorId = appointment.getDoctorId();
        this.priority = Objects.requireNonNull(appointment.getPriority(), "Appointment priority is required.");
        this.checkInTime = LocalDateTime.now();
        this.queueStatus = QueueStatus.WAITING;
    }

    public String getTokenNumber() { return tokenNumber; }
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public AppointmentPriority getPriority() { return priority; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public QueueStatus getQueueStatus() { return queueStatus; }

    public void changeQueueStatus(QueueStatus next) {
        Objects.requireNonNull(next, "Queue status is required.");
        boolean allowed =
                (queueStatus == QueueStatus.WAITING && next == QueueStatus.CALLED)
                        || (queueStatus == QueueStatus.CALLED && (next == QueueStatus.IN_CONSULTATION
                        || next == QueueStatus.NO_RESPONSE || next == QueueStatus.CANCELLED))
                        || (queueStatus == QueueStatus.WAITING && next == QueueStatus.CANCELLED)
                        || (queueStatus == QueueStatus.IN_CONSULTATION && next == QueueStatus.COMPLETED);
        if (!allowed) throw new IllegalStateException("Invalid queue transition: " + queueStatus + " -> " + next);
        queueStatus = next;
    }

    @Override public String toString() {
        return tokenNumber + " | appointment=" + appointmentId + " | patient=" + patientId
                + " | doctor=" + doctorId + " | priority=" + priority + " | " + queueStatus;
    }
}
