package use_cases.filter_calendar;

import entities.Event;

import java.util.List;

public class FilterCalendarOutputData {

    private final List<Event> events;

    public FilterCalendarOutputData(List<Event> events) {
        this.events = List.copyOf(events);
    }

    public List<Event> getEvents() {
        return events;
    }
}
