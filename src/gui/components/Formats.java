package gui.components;

import Appointment.model.AppointmentPriority;
import Appointment.model.AppointmentStatus;
import Appointment.model.QueueStatus;
import Consultation.Model.ConsultationStatus;
import Consultation.Model.PrescriptionStatus;
import model.billing.InvoiceStatus;
import model.pharmacy.StockStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Presentation formatting shared by all screens (money, dates, status labels). */
public final class Formats {

    public static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    private Formats() {
    }

    public static String money(double value) {
        return String.format(Locale.ENGLISH, "EGP %,.2f", value);
    }

    public static String moneyShort(double value) {
        return String.format(Locale.ENGLISH, "EGP %,.0f", value);
    }

    public static String date(LocalDate date) {
        return date == null ? "—" : SHORT_DATE.format(date);
    }

    public static String time(LocalTime time) {
        return time == null ? "—" : TIME.format(time);
    }

    public static String day(DayOfWeek day) {
        return day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }

    public static String days(List<DayOfWeek> days) {
        return days.stream().sorted().map(Formats::day).collect(Collectors.joining(" · "));
    }

    public static String invoiceLabel(InvoiceStatus status) {
        return switch (status) {
            case PAID -> "Paid";
            case PARTIALLY_PAID -> "Partially paid";
            case UNPAID -> "Unpaid";
        };
    }

    public static Chip.Kind invoiceKind(InvoiceStatus status) {
        return switch (status) {
            case PAID -> Chip.Kind.SUCCESS;
            case PARTIALLY_PAID -> Chip.Kind.WARNING;
            case UNPAID -> Chip.Kind.DANGER;
        };
    }

    public static String stockLabel(StockStatus status) {
        return switch (status) {
            case IN_STOCK -> "In stock";
            case LOW_STOCK -> "Low stock";
            case OUT_OF_STOCK -> "Out of stock";
        };
    }

    public static Chip.Kind stockKind(StockStatus status) {
        return switch (status) {
            case IN_STOCK -> Chip.Kind.SUCCESS;
            case LOW_STOCK -> Chip.Kind.WARNING;
            case OUT_OF_STOCK -> Chip.Kind.DANGER;
        };
    }

    // -------------------------------------------------- appointments & queue

    public static String appointmentLabel(AppointmentStatus status) {
        return switch (status) {
            case BOOKED -> "Booked";
            case CHECKED_IN -> "Checked in";
            case IN_PROGRESS -> "In progress";
            case COMPLETED -> "Completed";
            case CANCELLED -> "Cancelled";
            case NO_SHOW -> "No show";
        };
    }

    public static Chip.Kind appointmentKind(AppointmentStatus status) {
        return switch (status) {
            case BOOKED -> Chip.Kind.INFO;
            case CHECKED_IN -> Chip.Kind.SUCCESS;
            case IN_PROGRESS -> Chip.Kind.SOLID;
            case COMPLETED -> Chip.Kind.NEUTRAL;
            case CANCELLED -> Chip.Kind.WARNING;
            case NO_SHOW -> Chip.Kind.DANGER;
        };
    }

    public static String priorityLabel(AppointmentPriority priority) {
        return switch (priority) {
            case URGENT -> "Urgent";
            case HIGH -> "High";
            case NORMAL -> "Normal";
        };
    }

    public static Chip.Kind priorityKind(AppointmentPriority priority) {
        return switch (priority) {
            case URGENT -> Chip.Kind.DANGER;
            case HIGH -> Chip.Kind.WARNING;
            case NORMAL -> Chip.Kind.NEUTRAL;
        };
    }

    public static String queueLabel(QueueStatus status) {
        return switch (status) {
            case WAITING -> "Waiting";
            case CALLED -> "Called";
            case IN_CONSULTATION -> "With doctor";
            case COMPLETED -> "Done";
            case NO_RESPONSE -> "No response";
            case CANCELLED -> "Cancelled";
        };
    }

    public static Chip.Kind queueKind(QueueStatus status) {
        return switch (status) {
            case WAITING -> Chip.Kind.INFO;
            case CALLED -> Chip.Kind.WARNING;
            case IN_CONSULTATION -> Chip.Kind.SOLID;
            case COMPLETED -> Chip.Kind.SUCCESS;
            case NO_RESPONSE -> Chip.Kind.DANGER;
            case CANCELLED -> Chip.Kind.NEUTRAL;
        };
    }

    // ---------------------------------------------- consultations & prescriptions

    public static String consultationLabel(ConsultationStatus status) {
        return status == ConsultationStatus.COMPLETED ? "Completed" : "In progress";
    }

    public static Chip.Kind consultationKind(ConsultationStatus status) {
        return status == ConsultationStatus.COMPLETED ? Chip.Kind.SUCCESS : Chip.Kind.SOLID;
    }

    public static String prescriptionLabel(PrescriptionStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case PARTIALLY_FULFILLED -> "Partly dispensed";
            case FULFILLED -> "Dispensed";
            case REJECTED -> "Not dispensed";
        };
    }

    public static Chip.Kind prescriptionKind(PrescriptionStatus status) {
        return switch (status) {
            case PENDING -> Chip.Kind.WARNING;
            case PARTIALLY_FULFILLED -> Chip.Kind.INFO;
            case FULFILLED -> Chip.Kind.SUCCESS;
            case REJECTED -> Chip.Kind.DANGER;
        };
    }

    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    public static String dateTime(java.time.LocalDateTime value) {
        return value == null ? "—" : DATE_TIME.format(value);
    }

    /** "Today", "Tomorrow", "Yesterday" or a short date. */
    public static String relativeDay(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.equals(today)) {
            return "Today";
        }
        if (date.equals(today.plusDays(1))) {
            return "Tomorrow";
        }
        if (date.equals(today.minusDays(1))) {
            return "Yesterday";
        }
        return date(date);
    }

    /** "just now", "12 min", "1 h 05 min". */
    public static String waited(java.time.LocalDateTime since) {
        long minutes = java.time.Duration.between(since, java.time.LocalDateTime.now()).toMinutes();
        if (minutes < 1) {
            return "just now";
        }
        if (minutes < 60) {
            return minutes + " min";
        }
        if (minutes < 60 * 24) {
            return String.format("%d h %02d min", minutes / 60, minutes % 60);
        }
        return (minutes / (60 * 24)) + " d";
    }

    public static String firstName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        return fullName.trim().split("\\s+")[0];
    }
}
