package use_cases.load_calendar;

import java.util.List;

import entities.Course;
import entities.Event;

/**
 * What the load-calendar use case needs from storage: everything, read-only.
 */
public interface LoadCalendarDataAccessInterface {

    /**
     * Returns every stored course, ordered by code.
     *
     * @return the courses
     * @throws use_cases.common.DataAccessException if storage fails
     */
    List<Course> findAllCourses();

    /**
     * Returns every stored event, ordered by date then name.
     *
     * @return the events
     * @throws use_cases.common.DataAccessException if storage fails
     */
    List<Event> findAllEvents();
}
