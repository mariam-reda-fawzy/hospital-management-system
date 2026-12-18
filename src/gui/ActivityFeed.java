package gui;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

/**
 * In-memory feed of things that happened during the session (patient
 * registered, stock dispensed, payment recorded...). Screens post to it and
 * the dashboard, notification bell and toasts listen to it (Observer).
 */
public class ActivityFeed {

    public enum Kind { INFO, SUCCESS, WARNING, DANGER }

    public record Entry(LocalTime time, String title, String detail, Kind kind) {
    }

    private static final int CAPACITY = 60;

    private final LinkedList<Entry> entries = new LinkedList<>();
    private final List<Consumer<Entry>> listeners = new ArrayList<>();

    public void post(String title, String detail, Kind kind) {
        Entry entry = new Entry(LocalTime.now().withNano(0), title, detail, kind);
        entries.addFirst(entry);
        while (entries.size() > CAPACITY) {
            entries.removeLast();
        }
        for (Consumer<Entry> listener : List.copyOf(listeners)) {
            listener.accept(entry);
        }
    }

    public List<Entry> recent(int limit) {
        return List.copyOf(entries.subList(0, Math.min(limit, entries.size())));
    }

    public void addListener(Consumer<Entry> listener) {
        listeners.add(listener);
    }

    public void removeListener(Consumer<Entry> listener) {
        listeners.remove(listener);
    }
}
