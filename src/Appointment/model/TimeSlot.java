package Appointment.model;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

public class TimeSlot implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LocalTime start;
    private final LocalTime end;

    public TimeSlot(LocalTime start, LocalTime end) {
        this.start = Objects.requireNonNull(start, "Start time is required.");
        this.end = Objects.requireNonNull(end, "End time is required.");
        if (!end.isAfter(start)) throw new IllegalArgumentException("End time must be after start time.");
    }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }

    public boolean overlaps(LocalTime otherStart, LocalTime otherEnd) {
        Objects.requireNonNull(otherStart, "Other start time is required.");
        Objects.requireNonNull(otherEnd, "Other end time is required.");
        if (!otherEnd.isAfter(otherStart)) throw new IllegalArgumentException("Invalid comparison time range.");
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }
}
