package Appointment.state;

import Appointment.model.AppointmentStatus;

public class InProgressAppointmentState implements AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.IN_PROGRESS; }
    @Override public boolean canTransitionTo(AppointmentStatus next) {
        return next == AppointmentStatus.COMPLETED;
    }
}
