package app;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;

/** Seeds a separate local SQLite database with repeatable presentation data. */
public final class DemoDataLoader {
    private static final String COURSE_ID = "demo-csc207";

    private DemoDataLoader() { }

    /**
     * Initializes the schema and adds demo rows only when the demo database has no events.
     *
     * @param database isolated demo database
     * @throws IOException if the schema cannot be read
     * @throws SQLException if a database operation fails
     */
    public static void seed(Database database) throws IOException, SQLException {
        database.initSchema();
        final SqliteCourseDataAccessObject courses = new SqliteCourseDataAccessObject(database);
        final SqliteEventDataAccessObject events = new SqliteEventDataAccessObject(database);
        if (courses.findAll().stream().noneMatch(course -> course.getId().equals(COURSE_ID))) {
            courses.saveAll(List.of(new Course(COURSE_ID, "CSC207H1", "Software Design", "#3568A8")));
        }
        if (!events.findAll().isEmpty()) {
            return;
        }

        final LocalDate today = LocalDate.now();
        events.saveAll(List.of(
                new Event("demo-reading", "Read prefix tree notes", today.plusDays(1).toString(),
                        false, COURSE_ID, null),
                new Event("demo-quiz", "Quiz 1", today.minusDays(1).toString(),
                        false, COURSE_ID, new GradeInfo(20.0, 10.0, 8.0)),
                new Event("demo-final", "Final project", today.plusDays(12).toString(),
                        false, COURSE_ID, new GradeInfo(40.0, 100.0, null)),
                new Event("demo-personal", "Study break", today.plusDays(2).toString(),
                        false, Event.PERSONAL_COURSE_ID, null)));
    }
}
