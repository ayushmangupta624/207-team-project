package frameworks_and_drivers.data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entities.Course;
import entities.Event;
import entities.GradeInfo;

class SqliteEventDataAccessObjectTest {

    @TempDir
    Path tmp;

    private SqliteCourseDataAccessObject courses;
    private SqliteEventDataAccessObject events;

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database("jdbc:sqlite:" + tmp.resolve("test.db"));
        db.initSchema();
        courses = new SqliteCourseDataAccessObject(db);
        events = new SqliteEventDataAccessObject(db);
        courses.save(new Course("207", "CSC207H1", "Software Design", Course.DEFAULT_COLOUR));
        courses.save(new Course("237", "MAT237Y1", "Multivariable Calculus", Course.DEFAULT_COLOUR));
    }

    @Test
    void roundTripsGradedEvent() throws Exception {
        events.save(new Event("e1", "Midterm", "2026-10-15", true, "207",
                new GradeInfo(25.0, 50.0, 42.0)));

        Event e = events.findById("e1").orElseThrow();
        assertEquals("Midterm", e.getName());
        assertEquals("2026-10-15", e.getDate());
        assertTrue(e.isCompleted());
        assertEquals("207", e.getCourseID());
        GradeInfo g = e.getGrade().orElseThrow();
        assertEquals(25.0, g.getWeight());
        assertEquals(50.0, g.getTotal());
        assertEquals(42.0, g.getEarned());
    }

    @Test
    void roundTripsUnmarkedGradedEvent() throws Exception {
        events.save(new Event("e1", "A1", "2026-10-01", false, "207",
                new GradeInfo(10.0, 100.0, null)));

        Event e = events.findById("e1").orElseThrow();
        assertTrue(e.isGraded());
        assertFalse(e.getGrade().orElseThrow().isMarked());
        assertFalse(e.isCompleted());
    }

    @Test
    void roundTripsImportedUnmarkedAssessmentAndWeight() throws Exception {
        Event imported = new Event("imported", "Essay", "2026-10-14", false, "207",
                new GradeInfo(15.0, 100.0, null));
        events.save(imported);

        Event loaded = events.findById("imported").orElseThrow();
        assertEquals("Essay", loaded.getName());
        assertEquals(15.0, loaded.getGrade().orElseThrow().getWeight());
        assertFalse(loaded.getGrade().orElseThrow().isMarked());
    }

    @Test
    void roundTripsPersonalEvent() throws Exception {
        events.save(new Event("p1", "Dentist", "2026-10-03", false, null, null));

        Event e = events.findById("p1").orElseThrow();
        assertEquals(Event.PERSONAL_COURSE_ID, e.getCourseID());
        assertFalse(e.isGraded());
    }

    @Test
    void saveUpdatesExistingEvent() throws Exception {
        events.save(new Event("e1", "A1", "2026-10-01", false, "207",
                new GradeInfo(10.0, 100.0, null)));
        Event e = events.findById("e1").orElseThrow();
        e.setGradeEarned(88.0);
        events.save(e);

        Event updated = events.findById("e1").orElseThrow();
        assertTrue(updated.isCompleted());
        assertEquals(88.0, updated.getGrade().orElseThrow().getEarned());
        assertEquals(1, events.findAll().size());
    }

    @Test
    void findAllOrdersByDate() throws Exception {
        events.saveAll(List.of(
                new Event("b", "Later", "2026-11-01", false, "207", null),
                new Event("a", "Earlier", "2026-09-01", false, null, null)));

        List<Event> all = events.findAll();
        assertEquals("a", all.get(0).getId());
        assertEquals("b", all.get(1).getId());
    }

    @Test
    void findByCourseFiltersByCourseAndPersonal() throws Exception {
        events.saveAll(List.of(
                new Event("e1", "A1", "2026-10-01", false, "207", null),
                new Event("e2", "PS1", "2026-10-02", false, "237", null),
                new Event("p1", "Gym", "2026-10-03", false, null, null)));

        assertEquals(List.of("e1"), ids(events.findByCourse("207")));
        assertEquals(List.of("e2"), ids(events.findByCourse("237")));
        assertEquals(List.of("p1"), ids(events.findByCourse(Event.PERSONAL_COURSE_ID)));
    }

    @Test
    void deleteRemovesEvent() throws Exception {
        events.save(new Event("e1", "A1", "2026-10-01", false, "207", null));

        assertTrue(events.delete("e1"));
        assertTrue(events.findById("e1").isEmpty());
        assertFalse(events.delete("e1"));
    }

    @Test
    void rejectsEventForUnknownCourse() throws Exception {
        assertThrows(SQLException.class, () ->
                events.save(new Event("e1", "A1", "2026-10-01", false, "999", null)));
    }

    @Test
    void failedBatchSavesNothing() throws Exception {
        assertThrows(SQLException.class, () -> events.saveAll(List.of(
                new Event("e1", "A1", "2026-10-01", false, "207", null),
                new Event("e2", "A2", "2026-10-02", false, "999", null))));

        assertTrue(events.findById("e1").isEmpty());
    }

    private static List<String> ids(List<Event> list) {
        return list.stream().map(Event::getId).toList();
    }
}
