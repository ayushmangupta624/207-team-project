package use_cases.modify_calendar;

import entities.Event;

import java.util.Optional;

// defines how we retrieve, save, update, and delete events
public interface ModifyCalendarDataAccessInterface {

    // finds an event using ID
    Optional<Event> findById(String eventId);

    // saves a new event
    void add(Event event);

    // update event
    void update(Event event);

    // remove event using ID
    void delete(String eventId);
}
