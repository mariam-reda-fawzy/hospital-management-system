package Appointment.state;

import Appointment.model.AppointmentStatus;

public interface AppointmentState {
    AppointmentStatus getStatus();
    boolean canTransitionTo(AppointmentStatus next);
}
