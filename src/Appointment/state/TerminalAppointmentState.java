package Appointment.state;

import Appointment.model.AppointmentStatus;

public class TerminalAppointmentState implements AppointmentState {
    private final AppointmentStatus status;

    public TerminalAppointmentState(AppointmentStatus status) {
        if (status != AppointmentStatus.COMPLETED
                && status != AppointmentStatus.CANCELLED
                && status != AppointmentStatus.NO_SHOW) {
            throw new IllegalArgumentException("A terminal appointment status is required.");
        }
        this.status = status;
    }

    @Override public AppointmentStatus getStatus() { return status; }
    @Override public boolean canTransitionTo(AppointmentStatus next) { return false; }
}
