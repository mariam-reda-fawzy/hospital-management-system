package gui.integration;

import Appointment.model.Appointment;
import Appointment.model.AppointmentStatus;
import gui.AppContext;
import people.Doctor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Works out which of a doctor's appointment slots are still free on a given day. */
public final class Slots {

    private Slots() {
    }

    /** Appointments that still hold their time slot (not cancelled, not a no-show). */
    public static boolean holdsSlot(Appointment a) {
        return a.getStatus() != AppointmentStatus.CANCELLED && a.getStatus() != AppointmentStatus.NO_SHOW;
    }

    /**
     * Free start times for the doctor on that date: inside working hours, in steps of the
     * doctor's appointment length, not in the past, not overlapping another booking.
     *
     * @param ignoreAppointmentId an appointment whose own slot counts as free (when rescheduling), or null
     * @param length              the visit length in minutes (normally the doctor's appointment duration)
     */
    public static List<LocalTime> free(AppContext ctx, Doctor doctor, LocalDate date, String ignoreAppointmentId,
                                       int length) {
        List<LocalTime> result = new ArrayList<>();
        if (doctor == null || date == null || !doctor.isActive()
                || !doctor.getWorkingDays().contains(date.getDayOfWeek())) {
            return result;
        }
        String doctorId = IdBridge.toAppointmentDoctor(doctor.getId());
        List<Appointment> sameDay = ctx.appointments().getAppointments().stream()
                .filter(a -> a.getDoctorId().equals(doctorId) && a.getDate().equals(date))
                .filter(Slots::holdsSlot)
                .filter(a -> !a.getId().equals(ignoreAppointmentId))
                .toList();
        int step = Math.max(5, doctor.getAppointmentDuration());
        LocalDateTime now = LocalDateTime.now();
        LocalTime t = doctor.getStartTime();
        while (!t.plusMinutes(length).isAfter(doctor.getEndTime()) && t.isBefore(doctor.getEndTime())) {
            LocalTime start = t;
            LocalTime end = t.plusMinutes(length);
            boolean past = LocalDateTime.of(date, start).isBefore(now);
            boolean taken = sameDay.stream().anyMatch(a -> a.getStartTime().isBefore(end) && start.isBefore(a.getEndTime()));
            if (!past && !taken) {
                result.add(start);
            }
            LocalTime next = t.plusMinutes(step);
            if (!next.isAfter(t)) {
                break; // wrapped past midnight
            }
            t = next;
        }
        return result;
    }

    /** The first day from {@code from} (up to 60 days ahead) on which the doctor has a free slot, or null. */
    public static LocalDate nextAvailableDay(AppContext ctx, Doctor doctor, LocalDate from) {
        for (int i = 0; i < 60; i++) {
            LocalDate day = from.plusDays(i);
            if (!free(ctx, doctor, day, null, doctor.getAppointmentDuration()).isEmpty()) {
                return day;
            }
        }
        return null;
    }
}
