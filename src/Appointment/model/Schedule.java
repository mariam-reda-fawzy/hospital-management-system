package Appointment.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class Schedule {
    private final Map<DayOfWeek, TimeSlot> workingHours = new EnumMap<>(DayOfWeek.class);

    public void setWorkingHours(DayOfWeek day, LocalTime start, LocalTime end) {
        Objects.requireNonNull(day, "Day is required.");
        workingHours.put(day, new TimeSlot(start, end));
    }

    public boolean isWithinWorkingHours(DayOfWeek day, LocalTime start, LocalTime end) {
        if (day == null || start == null || end == null || !end.isAfter(start)) return false;
        TimeSlot hours = workingHours.get(day);
        return hours != null && !start.isBefore(hours.getStart())
                && !end.isAfter(hours.getEnd());
    }

    public Map<DayOfWeek, TimeSlot> getWorkingHours() {
        return Collections.unmodifiableMap(workingHours);
    }
}
