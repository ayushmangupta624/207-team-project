package frameworks_and_drivers.data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entities.Assessment;
import entities.Course;
import entities.Event;
import entities.GradeInfo;

class SqliteGradeCalculatorDataAccessObjectTest {

    @TempDir
    Path tmp;

    private SqliteGradeCalculatorDataAccessObject dao;

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database("jdbc:sqlite:" + tmp.resolve("test.db"));
        db.initSchema();
        new SqliteCourseDataAccessObject(db).save(new Course("C1", "CSC207", "Software Design", "#ABCDEF"));
        new SqliteEventDataAccessObject(db).saveAll(List.of(
                new Event("e1", "Midterm", "2026-10-15", true, "C1", new GradeInfo(20.0, 40.0, 30.0)),
                new Event("e2", "Office hours", "2026-10-16", false, "C1", null)));
        dao = new SqliteGradeCalculatorDataAccessObject(db);
    }

    @Test
    void courseExistsOnlyForStoredCourses() {
        assertTrue(dao.courseExists("C1"));
        assertFalse(dao.courseExists("missing"));
    }

    @Test
    void returnsOnlyGradedEvents() {
        Assessment[] assessments = dao.get("C1");
        assertEquals(1, assessments.length);
        assertEquals("Midterm", assessments[0].getName());
        assertEquals(30.0, assessments[0].getEarned());
        assertEquals(20.0, assessments[0].getWeight());
    }
}
