package frameworks_and_drivers.data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import frameworks_and_drivers.data_access.api.QuercusGet;
import entities.Course;

class SqliteCourseDataAccessObjectTest {

    @TempDir
    Path tmp;

    private SqliteCourseDataAccessObject dao;

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database("jdbc:sqlite:" + tmp.resolve("test.db"));
        db.initSchema();
        dao = new SqliteCourseDataAccessObject(db);
    }

    @Test
    void savesParsedQuercusCourses() throws Exception {
        String json = "["
                + "{\"id\": 123, \"course_code\": \"CSC207H1\", \"name\": \"Software Design\"},"
                + "{\"id\": 456, \"access_restricted_by_date\": true},"
                + "{\"id\": 789, \"course_code\": \"MAT237Y1\", \"name\": \"Multivariable Calculus\"}"
                + "]";

        dao.saveAll(QuercusGet.parseCourses(json));

        List<Course> all = dao.findAll();
        assertEquals(2, all.size());
        assertEquals("CSC207H1", all.get(0).getCode());
        assertEquals("Software Design", dao.findById("123").orElseThrow().getName());
        assertTrue(dao.findById("456").isEmpty());
    }

    @Test
    void resyncUpdatesNameButKeepsUserColour() throws Exception {
        dao.save(new Course("1", "CSC207H1", "Old Name", "#FF0000"));
        dao.save(new Course("1", "CSC207H1", "New Name", Course.DEFAULT_COLOUR));

        Course c = dao.findById("1").orElseThrow();
        assertEquals("New Name", c.getName());
        assertEquals("#FF0000", c.getColourHex());
        assertEquals(1, dao.findAll().size());
    }
}
