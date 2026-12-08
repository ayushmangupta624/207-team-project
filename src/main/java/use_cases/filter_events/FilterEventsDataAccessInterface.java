package use_cases.filter_events;

import java.util.List;

import entities.Event;

/**
 * What the filter-events use case needs from storage (Interface Segregation).
 */
public interface FilterEventsDataAccessInterface {

    /**
     * Returns every stored event, ordered by date then name.
     *
     * @return the events
     * @throws use_cases.common.DataAccessException if storage fails
     */
    List<Event> findAllEvents();
}
