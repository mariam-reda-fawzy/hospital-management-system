
package managers;

import people.Department;
import people.Doctor;

import java.util.ArrayList;
import java.time.LocalTime;
import java.time.DayOfWeek;

public class DoctorManager {
    private ArrayList<Doctor> doctors;
    private static DoctorManager instance;

    private DoctorManager() {
        doctors = new ArrayList<>();
    }

    public static DoctorManager getInstance() {
        if (instance == null) {
            instance = new DoctorManager();
        }
        return instance;
    }

    // Get all doctors
    public ArrayList<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }

    public void setDoctors(ArrayList<Doctor> doctors) {
        if (doctors == null) {
            throw new IllegalArgumentException("Doctor list can't be null.");
        }

        this.doctors = new ArrayList<>(doctors);
        Doctor.continueNumberingAfter(this.doctors);
    }

    // Add doctor
    public void addDoctor(Doctor d) {
        if (d == null) {
            throw new IllegalArgumentException("Doctor can't be null.");
        }

        for (Doctor doctor : doctors) {
            if (doctor.getPhoneNumber().equals(d.getPhoneNumber())) {
                throw new IllegalArgumentException(
                        "Phone number already exists."
                );
            }
        }
        doctors.add(d);
    }

    // Search doctor by ID
    public Doctor searchDoctorById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid doctor ID.");
        }
        for (Doctor d : doctors) {
            if (d.getId().equalsIgnoreCase(id)) {
                return d;
            }
        }
        return null;
    }

    // Search doctor by name
    public ArrayList<Doctor> searchDoctorByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name can't be empty.");
        }

        ArrayList<Doctor> results = new ArrayList<>();

        for (Doctor d : doctors) {
            if (d.getName().toLowerCase()
                    .contains(name.trim().toLowerCase())) {
                results.add(d);
            }
        }

        return results;
    }

    // Search doctors by department
    public ArrayList<Doctor> searchDoctorsByDepartment(String departmentName) {

        if (departmentName == null || departmentName.isBlank()) {
            throw new IllegalArgumentException("Department can't be empty.");
        }

        ArrayList<Doctor> results = new ArrayList<>();

        for (Doctor d : doctors) {
            if (d.getDepartment().getName()
                    .equalsIgnoreCase(departmentName.trim())) {
                results.add(d);
            }
        }

        return results;
    }

    // Edit doctor name
    public void editDoctorName(String id, String newName) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setName(newName);
    }

    // Edit doctor phone
    public void editDoctorPhone(String id, String newPhone) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        if (newPhone == null || newPhone.isBlank()) {
            throw new IllegalArgumentException("Phone can't be empty.");
        }

        newPhone = newPhone.trim();

        for (Doctor doctor : doctors) {
            if (doctor != d &&
                    doctor.getPhoneNumber().equals(newPhone)) {
                throw new IllegalArgumentException(
                        "Phone number already exists."
                );
            }
        }

        d.setPhoneNumber(newPhone);
    }

    // Edit department
    public void editDoctorDepartment(String id, Department newDepartment) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setDepartment(newDepartment);
    }

    // Edit specialty
    public void editDoctorSpecialty(String id, String newSpecialty) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setSpecialty(newSpecialty);
    }

    // Edit working days
    public void editWorkingDays(
            String id, ArrayList<DayOfWeek> newWorkingDays) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setWorkingDays(newWorkingDays);
    }

    // Edit working hours
    public void editWorkingHours(
            String id, LocalTime startTime, LocalTime endTime) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setWorkingHours(startTime, endTime);
    }

    // Edit appointment duration
    public void editAppointmentDuration(String id, int duration) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setAppointmentDuration(duration);
    }

    // Edit consultation fee
    public void editConsultationFee(String id, double fee) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.setConsultationFee(fee);
    }

    // Deactivate doctor
    public void deactivateDoctor(String id) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.deactivate();
    }

    // Activate doctor
    public void activateDoctor(String id) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        d.activate();
    }

    // View doctor's schedule
    public String viewDoctorSchedule(String id) {

        Doctor d = searchDoctorById(id);

        if (d == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        return "Doctor: " + d.getName() +
                "\nWorking days: " + d.getWorkingDays() +
                "\nWorking hours: " + d.getStartTime() +
                " - " + d.getEndTime();
    }

    // Get doctor count
    public int getDoctorCount() {
        return doctors.size();
    }
}
