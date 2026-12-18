package people;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String phoneNumber;
    private Department department;
    private String specialty;

    private ArrayList<DayOfWeek> workingDays;
    private LocalTime startTime;
    private LocalTime endTime;

    private int appointmentDuration;
    private double consultationFee;

    private boolean active;

    private static int nextId = 1;

    // Generate unique doctor ID
    private static String generateId() {
        return String.format("DOC%03d", nextId++);
    }

    /** After loading saved doctors, continue numbering after the highest saved ID (no duplicate IDs). */
    public static void continueNumberingAfter(java.util.Collection<Doctor> existing) {
        for (Doctor d : existing) {
            nextId = Math.max(nextId, IdNumbers.suffix(d.getId()) + 1);
        }
    }

    // Constructor
   Doctor(String name, String phoneNumber,
                  Department department, String specialty,
                  ArrayList<DayOfWeek> workingDays,
                  LocalTime startTime, LocalTime endTime,
                  int appointmentDuration, double consultationFee) {

        setName(name);
        setPhoneNumber(phoneNumber);
        setDepartment(department);
        setSpecialty(specialty);
        setWorkingDays(workingDays);
        setWorkingHours(startTime, endTime);
        setAppointmentDuration(appointmentDuration);
        setConsultationFee(consultationFee);
        this.active = true;
        this.id = generateId();
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Department getDepartment() {
        return department;
    }

    public String getSpecialty() {
        return specialty;
    }

    public ArrayList<DayOfWeek> getWorkingDays() {
        return new ArrayList<>(workingDays);
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public boolean isActive() {
        return active;
    }


    public void setName(String name) {
        if (!Validations.isValidName(name)) {
            throw new IllegalArgumentException("Invalid doctor name.");
        }
        this.name = name.trim();
    }

    public void setPhoneNumber(String phoneNumber) {
        if (!Validations.isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public void setDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department can't be null.");
        }
        this.department = department;
    }

    public void setSpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Specialty can't be empty.");
        }
        this.specialty = specialty.trim();
    }

    public void setWorkingDays(ArrayList<DayOfWeek> workingDays) {
        if (workingDays == null || workingDays.isEmpty()) {
            throw new IllegalArgumentException("Working days can't be empty.");
        }
        this.workingDays = new ArrayList<>(workingDays);
    }

    public void setWorkingHours(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null ||
                !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Invalid working hours.");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public void setAppointmentDuration(int appointmentDuration) {
        if (appointmentDuration <= 0) {
            throw new IllegalArgumentException("Invalid appointment duration.");
        }
        this.appointmentDuration = appointmentDuration;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Fee can't be negative.");
        }
        this.consultationFee = consultationFee;
    }

    // Activate doctor
    public void activate() {
        active = true;
    }

    // Deactivate doctor
    public void deactivate() {
        active = false;
    }

    // Check whether an appointment is within working hours
    public boolean isAvailableAt(LocalDateTime appointmentTime) {

        if (!active || appointmentTime == null) {
            return false;
        }

        DayOfWeek day = appointmentTime.getDayOfWeek();

        if (!workingDays.contains(day)) {
            return false;
        }

        LocalTime appointmentStart = appointmentTime.toLocalTime();
        LocalTime appointmentEnd = appointmentStart.plusMinutes(appointmentDuration);

        return !appointmentStart.isBefore(startTime) && !appointmentEnd.isAfter(endTime);
    }

    // Display doctor information
    @Override
    public String toString() {
        return "Doctor ID: " + id +
                "\nName: " + name +
                "\nPhone: " + phoneNumber +
                "\nDepartment: " + department.getName() +
                "\nSpecialty: " + specialty +
                "\nWorking days: " + workingDays +
                "\nWorking hours: " + startTime + " - " + endTime +
                "\nAppointment duration: " + appointmentDuration + " minutes" +
                "\nConsultation fee: " + consultationFee +
                "\nActive: " + active;
    }

    // View schedules and medical history, examine patients, record diagnoses and notes,
    //request tests, prescribe medication, and complete consultations.
}
