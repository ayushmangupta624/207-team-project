package use_cases.mark_complete;

import java.util.Optional;

import entities.Event;

/**
 * What the mark-complete use case needs from storage (Interface Segregation).
 */
public interface MarkCompleteDataAccessInterface {

    /**
     * Looks up an event by id.
     *
     * @param eventId the id
     * @return the event, or empty if unknown
     */
    Optional<Event> findById(String eventId);

    /**
     * Stores the updated event.
     *
     * @param event the event
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void save(Event event);
}
