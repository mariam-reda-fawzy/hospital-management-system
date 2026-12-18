package Appointment.model;


public enum AppointmentPriority {
    URGENT(1),
    HIGH(2),
    NORMAL(3);

    private final int value;

    AppointmentPriority(int value) { this.value = value; }

    public int getValue() { return value; }
}
