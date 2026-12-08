package use_cases.edit_event;

import java.util.Optional;

import entities.Event;

/**
 * What the edit-event use case needs from storage (Interface Segregation).
 */
public interface EditEventDataAccessInterface {

    /**
     * Whether a course with the given id exists.
     *
     * @param courseId the course id
     * @return true if it exists
     */
    boolean courseExists(String courseId);

    /**
     * Looks up an event by id.
     *
     * @param eventId the id
     * @return the event, or empty if unknown
     */
    Optional<Event> findById(String eventId);

    /**
     * Replaces the stored event that has the same id.
     *
     * @param event the updated event
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void save(Event event);
}
