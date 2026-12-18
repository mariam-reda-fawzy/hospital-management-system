package gui;

import Appointment.model.Appointment;
import Appointment.model.AppointmentPriority;
import Appointment.model.QueueToken;
import Consultation.Model.Consultation;
import Consultation.Model.PrescriptionItem;
import Consultation.Model.VitalSigns;
import gui.integration.IdBridge;
import gui.integration.Slots;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.billing.Invoice;
import model.billing.InvoiceItem;
import model.billing.Payment;
import model.billing.PaymentMethod;
import model.exceptions.MedicationNotFoundException;
import patterns.strategy.FixedDiscountStrategy;
import patterns.strategy.PercentageDiscountStrategy;
import people.Department;
import people.Doctor;
import people.DoctorBuilder;
import people.Patient;
import people.PatientBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

/**
 * Sample records so the GUI has something to show until file persistence is
 * connected. Uses only the existing public backend API. Remove the call in
 * {@link App} to start with an empty hospital.
 */
final class DemoData {

    private DemoData() {
    }

    static void seed(AppContext ctx) {
        if (ctx.departments().getDepartmentCount() > 0) {
            return;
        }
        Map<String, Department> d = new LinkedHashMap<>();
        for (String name : new String[]{"Cardiology", "Pediatrics", "Dermatology", "Neurology",
                "Orthopedics", "General Medicine", "Dentistry"}) {
            Department dept = new Department(name);
            ctx.departments().addDepartment(dept);
            d.put(name, dept);
        }

        Doctor ahmed = doctor(ctx, "Ahmed Elsayed", "01555000101", d.get("Cardiology"), "Interventional cardiology",
                9, 17, 30, 450, SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY);
        Doctor sara = doctor(ctx, "Sara Mahmoud", "01555000102", d.get("Pediatrics"), "Neonatal care",
                10, 18, 20, 300, SATURDAY, SUNDAY, MONDAY, TUESDAY, WEDNESDAY);
        Doctor khaled = doctor(ctx, "Khaled Mostafa", "01555000103", d.get("Dermatology"), "Clinical dermatology",
                12, 20, 20, 350, SUNDAY, TUESDAY, THURSDAY);
        doctor(ctx, "Nadia Fawzy", "01555000104", d.get("Neurology"), "Epilepsy clinic",
                8, 14, 45, 500, MONDAY, WEDNESDAY, SATURDAY);
        Doctor omar = doctor(ctx, "Omar Tarek", "01555000105", d.get("Orthopedics"), "Sports injuries",
                9, 15, 30, 400, SUNDAY, MONDAY, WEDNESDAY, THURSDAY);
        Doctor laila = doctor(ctx, "Laila Adel", "01555000106", d.get("General Medicine"), "Family medicine",
                8, 16, 15, 200, SATURDAY, SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY);
        Doctor hany = doctor(ctx, "Hany Samir", "01555000107", d.get("Dentistry"), "Orthodontics",
                11, 19, 30, 300, SATURDAY, MONDAY, THURSDAY);
        ctx.doctors().deactivateDoctor(hany.getId());

        Patient mona = patient(ctx, "Mona Hassan", "01012345601", "12 Fouad St, Alexandria", 1991, 4, 12, "Hassan Ali", "01122334401");
        Patient omarAli = patient(ctx, "Omar Ali", "01012345602", "5 Sporting Rd, Alexandria", 2004, 9, 3, "Ali Fathy", "01122334402");
        Patient nour = patient(ctx, "Nour Samir", "01012345603", "40 Smouha St, Alexandria", 1979, 1, 25, "Samir Nabil", "01122334403");
        Patient youssef = patient(ctx, "Youssef Adel", "01012345604", "8 Miami Ave, Alexandria", 2017, 6, 14, "Adel Youssef", "01122334404");
        Patient salma = patient(ctx, "Salma Nabil", "01012345605", "21 Roushdy St, Alexandria", 1963, 11, 2, "Nabil Kamal", "01122334405");
        patient(ctx, "Karim Mostafa", "01012345606", "3 Gleem Sq, Alexandria", 1996, 3, 30, "Mostafa Karim", "01122334406");
        patient(ctx, "Laila Mahmoud", "01012345607", "17 Stanley Bridge, Alexandria", 1974, 8, 19, "Mahmoud Saad", "01122334407");
        patient(ctx, "Hana Ibrahim", "01012345608", "9 Kafr Abdou St, Alexandria", 1988, 12, 8, "Ibrahim Zaki", "01122334408");
        patient(ctx, "Mostafa Gamal", "01012345609", "60 Abu Qir St, Alexandria", 2000, 5, 21, "Gamal Hosny", "01122334409");
        patient(ctx, "Farida Sherif", "01012345610", "2 Saba Pasha St, Alexandria", 1958, 2, 11, "Sherif Adly", "01122334410");

        String paracetamol = med(ctx, "Paracetamol 500mg", "Analgesic", 30, 8, 120);
        med(ctx, "Amoxicillin 250mg", "Antibiotic", 25, 24, 50);
        med(ctx, "Ibuprofen 400mg", "NSAID", 20, 12, 18);
        String insulin = med(ctx, "Insulin Glargine", "Diabetes", 10, 340, 8);
        med(ctx, "Salbutamol Inhaler", "Respiratory", 10, 95, 35);
        med(ctx, "Omeprazole 20mg", "Gastro", 15, 18, 0);
        med(ctx, "Cetirizine 10mg", "Antihistamine", 15, 15, 64);
        String atorvastatin = med(ctx, "Atorvastatin 20mg", "Cardiovascular", 20, 42, 26);

        Invoice i1 = invoice(ctx, mona);
        item(ctx, i1, "Consultation – Dr. " + ahmed.getName(), 1, ahmed.getConsultationFee());
        item(ctx, i1, "ECG", 1, 250);
        item(ctx, i1, name(ctx, atorvastatin), 2, 42);
        ctx.billing().applyDiscount(i1.getId(), new PercentageDiscountStrategy(10));
        pay(ctx, i1, 300, PaymentMethod.CASH);

        Invoice i2 = invoice(ctx, omarAli);
        item(ctx, i2, "Consultation – Dr. " + laila.getName(), 1, laila.getConsultationFee());
        item(ctx, i2, name(ctx, paracetamol), 2, 8);
        pay(ctx, i2, i2.getRemaining(), PaymentMethod.CARD);

        Invoice i3 = invoice(ctx, nour);
        item(ctx, i3, "Consultation – Dr. " + khaled.getName(), 1, khaled.getConsultationFee());

        Invoice i4 = invoice(ctx, youssef);
        item(ctx, i4, "Consultation – Dr. " + omar.getName(), 1, omar.getConsultationFee());
        item(ctx, i4, "X-ray", 1, 300);
        ctx.billing().applyDiscount(i4.getId(), new FixedDiscountStrategy(50));
        pay(ctx, i4, i4.getRemaining(), PaymentMethod.CASH);

        Invoice i5 = invoice(ctx, salma);
        item(ctx, i5, "Consultation – Dr. " + sara.getName(), 1, sara.getConsultationFee());
        item(ctx, i5, name(ctx, insulin), 1, 340);
        pay(ctx, i5, 200, PaymentMethod.CARD);

        try {
            visits(ctx, ctx.patients().getAllPatients(), List.of(ahmed, sara, khaled, omar, laila), paracetamol);
        } catch (RuntimeException | IOException e) {
            // Sample visits are optional; the app works without them.
            System.out.println("Sample visits skipped: " + e.getMessage());
        }
    }

    /**
     * Books upcoming visits through the appointment facade, checks today's patients in, calls one
     * and opens a consultation with a prescription, so every screen has something to show.
     */
    private static void visits(AppContext ctx, List<Patient> patients, List<Doctor> doctors, String medicationId)
            throws IOException {
        if (!ctx.appointments().getAppointments().isEmpty()) {
            return;
        }
        AppointmentPriority[] priorities = {AppointmentPriority.NORMAL, AppointmentPriority.HIGH,
                AppointmentPriority.NORMAL, AppointmentPriority.URGENT, AppointmentPriority.NORMAL};
        List<Appointment> todays = new ArrayList<>();
        int n = 0;
        for (Doctor d : doctors) {
            LocalDate day = Slots.nextAvailableDay(ctx, d, LocalDate.now());
            if (day == null) {
                continue;
            }
            List<LocalTime> free = Slots.free(ctx, d, day, null, d.getAppointmentDuration());
            for (int k = 0; k < Math.min(3, free.size()); k++) {
                Patient p = patients.get(n % patients.size());
                LocalTime start = free.get(k * Math.max(1, free.size() / 4));
                Appointment a = ctx.appointments().bookAppointment(
                        IdBridge.toAppointmentPatient(p.getId()), IdBridge.toAppointmentDoctor(d.getId()),
                        IdBridge.toAppointmentDepartment(d.getDepartment().getId()),
                        day, start, start.plusMinutes(d.getAppointmentDuration()), priorities[n % priorities.length]);
                n++;
                if (day.equals(LocalDate.now())) {
                    todays.add(a);
                }
            }
        }
        // Today's first visits arrive; the first doctor calls their next patient and starts the consultation.
        for (int k = 0; k < Math.min(4, todays.size()); k++) {
            ctx.appointments().checkInPatient(todays.get(k).getId());
        }
        if (!todays.isEmpty()) {
            Appointment first = todays.get(0);
            QueueToken called = ctx.appointments().callNextPatient(first.getDoctorId());
            if (called != null) {
                ctx.appointments().startConsultation(called.getAppointmentId());
                Consultation c = ctx.consultations().openConsultation(ctx.nextId("CON"),
                        IdBridge.toPeoplePatient(called.getPatientId()), IdBridge.toPeopleDoctor(called.getDoctorId()),
                        called.getAppointmentId(), "Headache and mild fever for two days",
                        new VitalSigns("128/84", 88, 97, 37.9));
                String medName = ctx.medications().findById(medicationId).map(m -> m.getMedicineName()).orElse("Medication");
                ctx.prescriptions().createPrescription(ctx.nextId("RX"), c.getId(), List.of(
                        new PrescriptionItem(medicationId, medName, "500 mg", "Three times daily", 5, 15, "After meals")));
            }
        }
    }

    private static Doctor doctor(AppContext ctx, String name, String phone, Department dept, String specialty,
                                 int from, int to, int slot, double fee, DayOfWeek... days) {
        Doctor doctor = new DoctorBuilder()
                .setName(name)
                .setPhoneNumber(phone)
                .setDepartment(dept)
                .setSpecialty(specialty)
                .setWorkingDays(days)
                .setWorkingHours(LocalTime.of(from, 0), LocalTime.of(to, 0))
                .setAppointmentDuration(slot)
                .setConsultationFee(fee)
                .build();
        ctx.doctors().addDoctor(doctor);
        return doctor;
    }

    private static Patient patient(AppContext ctx, String name, String phone, String address, int y, int m, int day,
                                   String emergencyName, String emergencyPhone) {
        Patient patient = new PatientBuilder()
                .setName(name)
                .setPhoneNumber(phone)
                .setAddress(address)
                .setDateOfBirth(LocalDate.of(y, m, day))
                .setEmergencyContactName(emergencyName)
                .setEmergencyContactNumber(emergencyPhone)
                .build();
        ctx.patients().addPatient(patient);
        return patient;
    }

    private static String med(AppContext ctx, String name, String category, int reorder, double price, int stock) {
        String id = ctx.pharmacy().addMedication(name, category, reorder, price);
        if (stock > 0) {
            try {
                ctx.pharmacy().addStock(id, stock);
            } catch (MedicationNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
        return id;
    }

    private static String name(AppContext ctx, String medicationId) {
        return ctx.medications().findById(medicationId).orElseThrow().getMedicineName();
    }

    private static Invoice invoice(AppContext ctx, Patient p) {
        return ctx.billing().createInvoice(p.getName(), p.getId());
    }

    private static void item(AppContext ctx, Invoice inv, String description, int qty, double price) {
        ctx.billing().addItemToInvoice(inv.getId(), new InvoiceItem(description, qty, price));
    }

    private static void pay(AppContext ctx, Invoice inv, double amount, PaymentMethod method) {
        ctx.billing().recordPayment(inv.getId(), new Payment(LocalDate.now(), amount, method));
    }
}
