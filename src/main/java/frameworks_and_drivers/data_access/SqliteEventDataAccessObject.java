package frameworks_and_drivers.data_access;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import entities.Event;
import entities.GradeInfo;

public class SqliteEventDataAccessObject {

    private static final String COLUMNS = "id, name, date, completed, courseId, weight, total, earned";

    private static final String UPSERT_SQL =
            "INSERT INTO events (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT(id) DO UPDATE SET name = excluded.name, date = excluded.date, "
            + "completed = excluded.completed, courseId = excluded.courseId, "
            + "weight = excluded.weight, total = excluded.total, earned = excluded.earned";

    private final Database db;

    public SqliteEventDataAccessObject(Database db) {
        this.db = db;
    }

    public void save(Event event) throws SQLException {
        saveAll(List.of(event));
    }

    public void saveAll(List<Event> events) throws SQLException {
        try (Connection conn = db.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPSERT_SQL)) {
                for (Event e : events) {
                    bind(ps, e);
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

    public List<Event> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM events ORDER BY date, name");
    }

    public Optional<Event> findById(String id) throws SQLException {
        List<Event> found = query("SELECT " + COLUMNS + " FROM events WHERE id = ?", id);
        return found.stream().findFirst();
    }

    public List<Event> findByCourse(String courseId) throws SQLException {
        if (Event.PERSONAL_COURSE_ID.equals(courseId)) {
            return query("SELECT " + COLUMNS + " FROM events WHERE courseId IS NULL ORDER BY date, name");
        }
        return query("SELECT " + COLUMNS + " FROM events WHERE courseId = ? ORDER BY date, name", courseId);
    }

    public boolean delete(String id) throws SQLException {
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM events WHERE id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Event> query(String sql, String... params) throws SQLException {
        List<Event> events = new ArrayList<>();
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(fromRow(rs));
                }
            }
        }
        return events;
    }

    private static void bind(PreparedStatement ps, Event e) throws SQLException {
        ps.setString(1, e.getId());
        ps.setString(2, e.getName());
        ps.setString(3, e.getDate());
        ps.setBoolean(4, e.isCompleted());

        String courseId = e.getCourseID();
        if (Event.PERSONAL_COURSE_ID.equals(courseId)) {
            ps.setNull(5, Types.VARCHAR);
        } else {
            ps.setString(5, courseId);
        }

        Optional<GradeInfo> grade = e.getGrade();
        if (grade.isPresent()) {
            GradeInfo g = grade.get();
            ps.setDouble(6, g.getWeight());
            ps.setDouble(7, g.getTotal());
            if (g.isMarked()) {
                ps.setDouble(8, g.getEarned());
            } else {
                ps.setNull(8, Types.REAL);
            }
        } else {
            ps.setNull(6, Types.REAL);
            ps.setNull(7, Types.REAL);
            ps.setNull(8, Types.REAL);
        }
    }

    private static Event fromRow(ResultSet rs) throws SQLException {
        GradeInfo grade = null;
        Double weight = nullableDouble(rs, "weight");
        if (weight != null) {
            grade = new GradeInfo(
                    weight,
                    nullableDouble(rs, "total"),
                    nullableDouble(rs, "earned"));
        }
        return new Event(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("date"),
                rs.getBoolean("completed"),
                rs.getString("courseId"),
                grade);
    }

    public Database getDb() {
        return db;
    }

    private static Double nullableDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }
}
