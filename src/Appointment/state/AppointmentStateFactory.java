package Appointment.state;

import Appointment.model.AppointmentStatus;

public final class AppointmentStateFactory {
    private AppointmentStateFactory() { }

    public static AppointmentState from(AppointmentStatus status) {
        if (status == null)
            throw new IllegalArgumentException("Appointment status is required.");
        switch (status) {
            case BOOKED: return new BookedAppointmentState();
            case CHECKED_IN: return new CheckedInAppointmentState();
            case IN_PROGRESS: return new InProgressAppointmentState();
            case COMPLETED:
            case CANCELLED:
            case NO_SHOW: return new TerminalAppointmentState(status);
            default: throw new IllegalArgumentException("Unsupported appointment status: " + status);
        }
    }
}
