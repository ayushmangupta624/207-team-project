package use_cases.import_syllabus;

import java.util.List;

import entities.Event;
import use_cases.add_event.AddEventDataAccessInterface;

/**
 * What the import-syllabus use case needs from storage (Interface Segregation).
 */
public interface ImportSyllabusDataAccessInterface extends AddEventDataAccessInterface {

    /**
     * Stores several events in one transaction: all or nothing.
     *
     * @param events the events to store
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void saveAll(List<Event> events);

    /** Returns stored events so duplicate imports can be skipped safely. */
    List<Event> findAllEvents();
}
