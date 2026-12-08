package frameworks_and_drivers.data_access;

import entities.Course;
import entities.Event;
import use_cases.import_quercus.ImportQuercusDataAccessInterface;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SqliteImportQuercusDataAccess implements ImportQuercusDataAccessInterface {

    private final SqliteCourseDataAccessObject courses;
    private final SqliteEventDataAccessObject events;

    public SqliteImportQuercusDataAccess(Database db) {
        this.courses = new SqliteCourseDataAccessObject(db);
        this.events = new SqliteEventDataAccessObject(db);
    }

    @Override
    public void saveCourses(List<Course> courseList) {
        try {
            courses.saveAll(courseList);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save courses", e);
        }
    }

    @Override
    public void saveEvents(List<Event> eventList) {
        try {
            events.saveAll(eventList);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save assignments", e);
        }
    }

    @Override
    public Optional<Event> findEvent(String eventId) {
        try {
            return events.findById(eventId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not look up assignment", e);
        }
    }
}
