package frameworks_and_drivers.data_access;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import entities.Assessment;
import entities.Course;
import entities.Event;
import entities.GradeInfo;
import use_cases.add_event.AddEventDataAccessInterface;
import use_cases.delete_event.DeleteEventDataAccessInterface;
import use_cases.edit_event.EditEventDataAccessInterface;
import use_cases.filter_events.FilterEventsDataAccessInterface;
import use_cases.grade_calc.GradeCalculatorDataAccessInterface;
import use_cases.import_syllabus.ImportSyllabusDataAccessInterface;
import use_cases.load_calendar.LoadCalendarDataAccessInterface;
import use_cases.mark_complete.MarkCompleteDataAccessInterface;
import use_cases.common.DataAccessException;
import use_cases.search.SearchEventsDataAccessInterface;

/**
 * Adapts the SQLite DAOs to the small storage interfaces used by calendar and grade use cases.
 */
public final class SqliteCalendarDataAccessAdapter implements AddEventDataAccessInterface,
        EditEventDataAccessInterface, DeleteEventDataAccessInterface,
        LoadCalendarDataAccessInterface, FilterEventsDataAccessInterface,
        MarkCompleteDataAccessInterface, ImportSyllabusDataAccessInterface,
        GradeCalculatorDataAccessInterface, SearchEventsDataAccessInterface {

    private final SqliteCourseDataAccessObject courses;
    private final SqliteEventDataAccessObject events;

    /**
     * Creates the adapter around the existing DAOs.
     *
     * @param courses course DAO
     * @param events event DAO
     */
    public SqliteCalendarDataAccessAdapter(SqliteCourseDataAccessObject courses,
                                           SqliteEventDataAccessObject events) {
        this.courses = courses;
        this.events = events;
    }

    @Override
    public boolean courseExists(String courseId) {
        try {
            return courses.findById(courseId).isPresent();
        } catch (SQLException ex) {
            throw failure("Could not check the selected course", ex);
        }
    }

    @Override
    public void save(Event event) {
        try {
            events.save(event);
        } catch (SQLException ex) {
            throw failure("Could not save the event", ex);
        }
    }

    @Override
    public void saveAll(List<Event> eventsToSave) {
        try {
            events.saveAll(eventsToSave);
        } catch (SQLException ex) {
            throw failure("Could not save the events", ex);
        }
    }

    @Override
    public Optional<Event> findById(String eventId) {
        try {
            return events.findById(eventId);
        } catch (SQLException ex) {
            throw failure("Could not find the event", ex);
        }
    }

    @Override
    public boolean delete(String eventId) {
        try {
            return events.delete(eventId);
        } catch (SQLException ex) {
            throw failure("Could not delete the event", ex);
        }
    }

    @Override
    public List<Course> findAllCourses() {
        try {
            return courses.findAll();
        } catch (SQLException ex) {
            throw failure("Could not load courses", ex);
        }
    }

    @Override
    public List<Event> findAllEvents() {
        try {
            return events.findAll();
        } catch (SQLException ex) {
            throw failure("Could not load events", ex);
        }
    }

    @Override
    public Assessment[] get(String courseId) {
        try {
            return events.findByCourse(courseId).stream()
                    .filter(Event::isGraded)
                    .map(event -> {
                        GradeInfo grade = event.getGrade().orElseThrow();
                        return new Assessment(event.getName(), grade.getTotal(),
                                grade.isMarked() ? grade.getEarned() : null, grade.getWeight());
                    })
                    .toArray(Assessment[]::new);
        } catch (SQLException ex) {
            throw failure("Could not load course grades", ex);
        }
    }

    private static DataAccessException failure(String message, SQLException cause) {
        return new DataAccessException(message + ": " + cause.getMessage(), cause);
    }
}
