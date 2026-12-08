package frameworks_and_drivers.data_access;

import entities.Event;
import use_cases.filter_calendar.FilterCalendarDataAccessInterface;
import use_cases.modify_calendar.ModifyCalendarDataAccessInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;

public class InMemoryModifyCalendarDataAccess implements ModifyCalendarDataAccessInterface,
        FilterCalendarDataAccessInterface {

    private final Map<String, Event> events = new HashMap<>(); // stores events; key: ID, value: event

    @Override // select; searches hashmap for event using ID
    public Optional<Event> findById(String eventId) {
        return Optional.ofNullable(events.get(eventId));
        // wrap result in Optional object, which either contains an event or is empty
        // to prevent null pointer exception
    }

    @Override // insert
    public void add(Event event) {
        events.put(event.getId(), event); // id and event pair in hashmap
    }

    @Override // update
    public void update(Event event) {
        events.put(event.getId(), event); // id and event pair in hashmap
    }

    @Override // delete
    public void delete(String eventId) {
        events.remove(eventId);
    }

    // return a list of all events, used to display all event onto calendar
    @Override
    public List<Event> getAllEvents() {
        return new ArrayList<>(events.values());
    }
}
