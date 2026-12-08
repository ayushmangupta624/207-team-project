package frameworks_and_drivers.data_access;

import entities.Event;
import use_cases.filter_calendar.FilterCalendarDataAccessInterface;
import use_cases.modify_calendar.ModifyCalendarDataAccessInterface;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SqliteModifyCalendarDataAccess
        implements ModifyCalendarDataAccessInterface, FilterCalendarDataAccessInterface {

    // existing database DAO
    private final SqliteEventDataAccessObject dao;

    // connect to the existing DAO
    public SqliteModifyCalendarDataAccess(SqliteEventDataAccessObject dao) {
        this.dao = dao;
    }

    @Override
    public Optional<Event> findById(String eventId) {
        try {
            return dao.findById(eventId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find event", e);
        }
    }

    @Override
    public void add(Event event) {
        save(event);
    }

    @Override
    public void update(Event event) {
        save(event);
    }

    // save method handles both adding and updating
    private void save(Event event) {
        try {
            dao.save(event);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save event", e);
        }
    }

    @Override
    public void delete(String eventId) {
        try {
            dao.delete(eventId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete event", e);
        }
    }

    @Override
    public List<Event> getAllEvents() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve events", e);
        }
    }
}