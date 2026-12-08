package use_cases.delete_event;

import java.util.Optional;

import entities.Event;

/**
 * What the delete-event use case needs from storage (Interface Segregation).
 */
public interface DeleteEventDataAccessInterface {

    /**
     * Looks up an event by id.
     *
     * @param eventId the id
     * @return the event, or empty if unknown
     */
    Optional<Event> findById(String eventId);

    /**
     * Removes the event with the given id.
     *
     * @param eventId the id
     * @return true if a row was removed
     * @throws use_cases.common.DataAccessException if storage fails
     */
    boolean delete(String eventId);
}
