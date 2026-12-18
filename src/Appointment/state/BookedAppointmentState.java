package Appointment.state;

import Appointment.model.AppointmentStatus;

public class BookedAppointmentState implements AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.BOOKED; }
    @Override public boolean canTransitionTo(AppointmentStatus next) {
        return next == AppointmentStatus.CHECKED_IN
                || next == AppointmentStatus.CANCELLED
                || next == AppointmentStatus.NO_SHOW;
    }
}
