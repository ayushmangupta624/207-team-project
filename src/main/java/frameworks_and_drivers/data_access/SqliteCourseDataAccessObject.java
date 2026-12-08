package frameworks_and_drivers.data_access;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import entities.Course;

/**
 * Reads and writes Course rows in the SQLite database.
 * Any class that needs course data should go through this instead of writing SQL itself.
 */
public class SqliteCourseDataAccessObject {

    /*
    Insert the course, or update code/name if a course with that id already exists.
    colourHex is deliberately NOT overwritten on conflict so that re-syncing from
    Quercus doesn't wipe out a colour the user picked.
     */
    private static final String UPSERT_SQL =
            "INSERT INTO courses (id, code, name, colourHex) VALUES (?, ?, ?, ?) "
            + "ON CONFLICT(id) DO UPDATE SET code = excluded.code, name = excluded.name";

    private final Database db;

    public SqliteCourseDataAccessObject(Database db) {
        this.db = db;
    }

    public void save(Course course) throws SQLException {
        saveAll(List.of(course));
    }

    /*
    Save every course in a single transaction: either all of them are written or none are.
     */
    public void saveAll(List<Course> courses) throws SQLException {
        try (Connection conn = db.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {
                for (Course c : courses) {
                    ps.setString(1, c.getId());
                    ps.setString(2, c.getCode());
                    ps.setString(3, c.getName());
                    ps.setString(4, c.getColourHex());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Course> findAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, code, name, colourHex FROM courses ORDER BY code");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(fromRow(rs));
            }
        }
        return courses;
    }

    public Optional<Course> findById(String id) throws SQLException {
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, code, name, colourHex FROM courses WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        }
    }

    private static Course fromRow(ResultSet rs) throws SQLException {
        return new Course(
                rs.getString("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("colourHex"));
    }
}
