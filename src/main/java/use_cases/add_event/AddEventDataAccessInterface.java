package use_cases.add_event;

import entities.Event;

/**
 * What the add-event use case needs from storage. Kept deliberately small
 * (Interface Segregation) so the interactor cannot accidentally depend on more.
 */
public interface AddEventDataAccessInterface {

    /**
     * Whether a course with the given id exists.
     *
     * @param courseId the course id
     * @return true if it exists
     */
    boolean courseExists(String courseId);

    /**
     * Stores a new event.
     *
     * @param event the event to store
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void save(Event event);
}
