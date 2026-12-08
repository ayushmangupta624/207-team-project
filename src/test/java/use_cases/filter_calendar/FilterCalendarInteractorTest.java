package use_cases.filter_calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entities.Event;
import frameworks_and_drivers.data_access.InMemoryModifyCalendarDataAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class FilterCalendarInteractorTest {

    private List<String> shown;
    private FilterCalendarInteractor interactor;

    @BeforeEach
    void setUp() {
        InMemoryModifyCalendarDataAccess dao = new InMemoryModifyCalendarDataAccess();
        dao.add(new Event("1", "Lab 1", "2026-12-01", true, "CSC207", null));
        dao.add(new Event("2", "Final project", "2026-12-14", false, "CSC207", null));
        dao.add(new Event("3", "Final exam", "2026-12-18", false, "CSC111", null));
        dao.add(new Event("4", "Dentist", "2026-12-11", false, null, null));

        interactor = new FilterCalendarInteractor(dao, output ->
                shown = output.getEvents().stream().map(Event::getId).sorted().toList());
    }

    @Test
    void noFilterShowsEverything() {
        interactor.execute(new FilterCalendarInputData(null, false, ""));
        assertEquals(List.of("1", "2", "3", "4"), shown);
    }

    @Test
    void filtersByCourse() {
        interactor.execute(new FilterCalendarInputData("CSC207", false, ""));
        assertEquals(List.of("1", "2"), shown);
    }

    @Test
    void filtersPersonalEvents() {
        interactor.execute(new FilterCalendarInputData(Event.PERSONAL_COURSE_ID, false, null));
        assertEquals(List.of("4"), shown);
    }

    @Test
    void hidesCompleted() {
        interactor.execute(new FilterCalendarInputData("CSC207", true, ""));
        assertEquals(List.of("2"), shown);
    }

    @Test
    void searchesNamesIgnoringCase() {
        interactor.execute(new FilterCalendarInputData(null, false, "  FINAL "));
        assertEquals(List.of("2", "3"), shown);
    }
}
