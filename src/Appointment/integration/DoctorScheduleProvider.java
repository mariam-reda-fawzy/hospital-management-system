package Appointment.integration;

import Appointment.model.Schedule;

public interface DoctorScheduleProvider {
    boolean isActiveDoctor(String doctorId);
    Schedule getSchedule(String doctorId);
}
