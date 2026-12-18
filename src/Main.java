
import model.billing.*;
import model.exceptions.*;
import model.pharmacy.*;

import patterns.observer.*;
import patterns.strategy.*;

import people.*;
import repository.*;
import service.*;
import util.*;
import managers.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class Main {

    public static void main(String[] args) {

        // Load previously saved data
        HospitalDataPersistence.loadAllData();

        // Add sample data only if no departments exist
        if (DepartmentManager.getInstance().getDepartmentCount() == 0) {

            Department department = new Department(
                    "Cardiology"
            );

            DepartmentManager.getInstance().addDepartment(department);

            Doctor doctor = new DoctorBuilder()
                    .setName("Ahmed Mohamed")
                    .setPhoneNumber("01012345678")
                    .setDepartment(department)
                    .setSpecialty("Cardiologist")
                    .setWorkingDays(DayOfWeek.SUNDAY, DayOfWeek.MONDAY)
                    .setWorkingHours(
                            LocalTime.of(9, 0),
                            LocalTime.of(17, 0)
                    )
                    .setAppointmentDuration(30)
                    .setConsultationFee(300)
                    .build();

            DoctorManager.getInstance().addDoctor(doctor);

            Patient patient = new PatientBuilder()
                    .setName("Mariam Ali")
                    .setPhoneNumber("01112345678")
                    .setAddress("Alexandria")
                    .setDateOfBirth(LocalDate.of(2004, 5, 15))
                    .setEmergencyContactName("Sara Ali")
                    .setEmergencyContactNumber("01212345678")
                    .build();

            PatientManager.getInstance().addPatient(patient);
        }

        // Display counts
        System.out.println("Patients: " +
                PatientManager.getInstance().getPatientCount());

        System.out.println("Doctors: " +
                DoctorManager.getInstance().getDoctorCount());

        System.out.println("Departments: " +
                DepartmentManager.getInstance().getDepartmentCount());

        // Save
        HospitalDataPersistence.saveAllData();
    }
}