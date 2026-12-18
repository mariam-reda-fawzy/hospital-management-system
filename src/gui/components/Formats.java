package gui.components;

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

    public static String firstName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        return fullName.trim().split("\\s+")[0];
    }
}
