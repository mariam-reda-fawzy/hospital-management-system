package gui;

import java.util.EnumSet;
import java.util.Set;

import static gui.NavItem.APPOINTMENTS;
import static gui.NavItem.BILLING;
import static gui.NavItem.CONSULTATIONS;
import static gui.NavItem.DASHBOARD;
import static gui.NavItem.PATIENTS;
import static gui.NavItem.PHARMACY;
import static gui.NavItem.QUEUE;
import static gui.NavItem.REPORTS;

/** The hospital roles and the modules each role can open (role-based navigation). */
public enum Role {
    ADMINISTRATOR("Administrator", "shield", "Full access to every module",
            EnumSet.allOf(NavItem.class)),
    RECEPTIONIST("Receptionist", "users", "Registration, bookings and the queue",
            EnumSet.of(DASHBOARD, PATIENTS, APPOINTMENTS, QUEUE)),
    DOCTOR("Doctor", "stethoscope", "Schedule, patient files and consultations",
            EnumSet.of(DASHBOARD, PATIENTS, APPOINTMENTS, QUEUE, CONSULTATIONS)),
    PHARMACIST("Pharmacist", "pill", "Prescriptions and inventory",
            EnumSet.of(DASHBOARD, PHARMACY)),
    ACCOUNTANT("Accountant", "cash", "Invoices, payments and reports",
            EnumSet.of(DASHBOARD, BILLING, REPORTS));

    private final String label;
    private final String icon;
    private final String description;
    private final Set<NavItem> modules;

    Role(String label, String icon, String description, Set<NavItem> modules) {
        this.label = label;
        this.icon = icon;
        this.description = description;
        this.modules = modules;
    }

    public String label() {
        return label;
    }

    public String icon() {
        return icon;
    }

    public String description() {
        return description;
    }

    public boolean canAccess(NavItem item) {
        return modules.contains(item);
    }

    /** Doctors can read patient files but registration belongs to the front desk. */
    public boolean canEditPatients() {
        return this == ADMINISTRATOR || this == RECEPTIONIST;
    }

    /** Booking, rescheduling, cancelling and checking patients in belong to the front desk. */
    public boolean canManageAppointments() {
        return this == ADMINISTRATOR || this == RECEPTIONIST;
    }

    /** Starting and completing consultations, and prescribing, belong to doctors. */
    public boolean canConsult() {
        return this == ADMINISTRATOR || this == DOCTOR;
    }

    /** Dispensing prescriptions belongs to the pharmacy. */
    public boolean canDispense() {
        return this == ADMINISTRATOR || this == PHARMACIST;
    }
}
