package people;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;

public class DoctorBuilder {

    private String name;
    private String phoneNumber;
    private Department department;
    private String specialty;
    private ArrayList<DayOfWeek> workingDays;
    private LocalTime startTime;
    private LocalTime endTime;
    private int appointmentDuration;
    private double consultationFee;

    public DoctorBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public DoctorBuilder setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public DoctorBuilder setDepartment(Department department) {
        this.department = department;
        return this;
    }

    public DoctorBuilder setSpecialty(String specialty) {
        this.specialty = specialty;
        return this;
    }

    public DoctorBuilder setWorkingDays(ArrayList<DayOfWeek> workingDays) {
        this.workingDays = workingDays;
        return this;
    }

    public DoctorBuilder setWorkingDays(DayOfWeek... days) {
        this.workingDays = new ArrayList<>(Arrays.asList(days));
        return this;
    }

    public DoctorBuilder setWorkingHours(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
        return this;
    }

    public DoctorBuilder setAppointmentDuration(int minutes) {
        this.appointmentDuration = minutes;
        return this;
    }

    public DoctorBuilder setConsultationFee(double fee) {
        this.consultationFee = fee;
        return this;
    }

    // Validation happens inside Doctor's setters
    public Doctor build() {
        return new Doctor(
                name,
                phoneNumber,
                department,
                specialty,
                workingDays,
                startTime,
                endTime,
                appointmentDuration,
                consultationFee
        );
    }
}