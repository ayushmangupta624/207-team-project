package interface_adapters.calendar;

import java.util.HashMap;
import java.util.Map;
import entities.Event;
import java.util.List;

public class CalendarViewModel {
    private final Map<String, Integer> eventCounts = new HashMap<>();
    private List<Event> events = List.of(); // events to be displayed

    public int eventCount(String date) {
        return eventCounts.getOrDefault(date, 0);
    }

    public void addEvent(String date) {
        eventCounts.merge(date, 1, Integer::sum);
    }

    public void removeEvent(String date) {
        // returning null removes the entry once the count reaches 0
        eventCounts.computeIfPresent(date, (key, count) -> count > 1 ? count - 1 : null);
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = List.copyOf(events);
    }
}