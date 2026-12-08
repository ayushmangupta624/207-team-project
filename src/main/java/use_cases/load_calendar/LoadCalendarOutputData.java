package use_cases.load_calendar;

import java.util.List;

import entities.Course;
import entities.Event;

/**
 * Everything the calendar screen needs after loading.
 *
 * @param courses all courses
 * @param events  all events
 */
public record LoadCalendarOutputData(List<Course> courses, List<Event> events) {
}
