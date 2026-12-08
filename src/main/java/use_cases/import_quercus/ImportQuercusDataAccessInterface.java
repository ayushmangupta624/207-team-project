package use_cases.import_quercus;

import entities.Course;
import entities.Event;

import java.util.List;
import java.util.Optional;

public interface ImportQuercusDataAccessInterface {

    void saveCourses(List<Course> courses);

    void saveEvents(List<Event> events);

    Optional<Event> findEvent(String eventId);
}
