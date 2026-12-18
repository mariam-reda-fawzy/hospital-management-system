package Appointment.integration;

import Appointment.model.Schedule;
import mariam.Doctor;
import mariam.DoctorManager;
import java.time.DayOfWeek;

public class DoctorManagerAdapter implements DoctorScheduleProvider {
    private final DoctorManager doctorManager;

    public DoctorManagerAdapter(DoctorManager doctorManager) {
        if (doctorManager == null)
            throw new IllegalArgumentException("DoctorManager cannot be null.");

        this.doctorManager = doctorManager;
    }

    @Override
    public boolean isActiveDoctor(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return false;
        }
        Doctor doctor = doctorManager.searchDoctorById(doctorId);
        return doctor != null && doctor.isActive();
    }

    @Override
    public Schedule getSchedule(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return null;
        }
        Doctor doctor = doctorManager.searchDoctorById(doctorId);

        if (doctor == null || !doctor.isActive()) {
            return null;
        }
        Schedule schedule = new Schedule();
        for (DayOfWeek day : doctor.getWorkingDays()) {
            schedule.setWorkingHours(day, doctor.getStartTime(), doctor.getEndTime());
        }
        return schedule;
    }
}