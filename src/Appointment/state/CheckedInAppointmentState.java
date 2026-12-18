package Appointment.state;

import Appointment.model.AppointmentStatus;

public class CheckedInAppointmentState implements AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.CHECKED_IN; }
    @Override public boolean canTransitionTo(AppointmentStatus next) {
        return next == AppointmentStatus.IN_PROGRESS
                || next == AppointmentStatus.CANCELLED
                || next == AppointmentStatus.NO_SHOW;
    }
}
