package frameworks_and_drivers.data_access;

import entities.Course;
import entities.Event;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;

import java.sql.SQLException;
import java.util.ArrayList;

/** Supplies the grade breakdown with courses and events stored in SQLite. */
public class SqliteGradeDataAccess implements GradeDataAccessInterface {

    private final SqliteCourseDataAccessObject courses;
    private final SqliteEventDataAccessObject events;

    public SqliteGradeDataAccess(Database db) {
        this.courses = new SqliteCourseDataAccessObject(db);
        this.events = new SqliteEventDataAccessObject(db);
    }

    @Override
    public ArrayList<Course> getAllCourses() {
        try {
            return new ArrayList<>(courses.findAll());
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load courses", e);
        }
    }

    @Override
    public ArrayList<Event> getEventsByCourseID(String courseId) {
        try {
            return new ArrayList<>(events.findByCourse(courseId));
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load events", e);
        }
    }
}
