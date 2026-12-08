package use_cases.modify_calendar;

import entities.Event;
import frameworks_and_drivers.data_access.InMemoryModifyCalendarDataAccess;
import interface_adapters.modify_calendar.ModifyCalendarPresenter;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;

class ModifyCalendarInteractorTest {

    private InMemoryModifyCalendarDataAccess dao;
    private ModifyCalendarViewModel viewModel;
    private ModifyCalendarInteractor interactor;

    @BeforeEach
    void setUp() {
        // create fresh storage before each test
        dao = new InMemoryModifyCalendarDataAccess();

        // connect presenter and viewmodel
        viewModel = new ModifyCalendarViewModel();
        ModifyCalendarPresenter presenter = new ModifyCalendarPresenter(viewModel);

        // create interactor for testing
        interactor = new ModifyCalendarInteractor(dao, presenter);
    }

    @Test
    void testCreatePersonalEvent() {
        // create personal event
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Appointment", "2026-12-15",
                "ID-Personal", false, false,
                null, null, null));

        // check success and stored event
        assertTrue(viewModel.isSuccessful());
        assertEquals(1, dao.getAllEvents().size());

        Event event = dao.getAllEvents().get(0);
        assertEquals("Appointment", event.getName());
        assertFalse(event.isGraded());
    }

    @Test
    void testCreateGradedEvent() {
        // create graded event with earned marks
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, true,
                20.0, 100.0, 85.0));

        // check grade information and completion
        assertTrue(viewModel.isSuccessful());

        Event event = dao.getAllEvents().get(0);
        assertTrue(event.isGraded());
        assertTrue(event.isCompleted());
        assertEquals(85.0, event.getGrade().get().getEarned());
    }

    @Test
    void testCreateUnmarkedEvent() {
        // create graded event without earned marks
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Exam", "2026-12-18",
                "CSC207", false, true,
                40.0, 100.0, null));

        // check that event is graded but not marked
        assertTrue(viewModel.isSuccessful());

        Event event = dao.getAllEvents().get(0);
        assertTrue(event.isGraded());
        assertFalse(event.isCompleted());
        assertFalse(event.getGrade().get().isMarked());
    }

    @Test
    void testEditEvent() {
        // create original event
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        // retrieve original ID
        String id = dao.getAllEvents().get(0).getId();

        // update existing event using same ID
        interactor.saveEvent(new ModifyCalendarInputData(
                id, "Assignment Extension", "2026-12-18",
                "CSC207", true, false,
                null, null, null));

        // check updated information and ensure no duplicate
        assertTrue(viewModel.isSuccessful());
        assertEquals(1, dao.getAllEvents().size());

        Event event = dao.findById(id).get();
        assertEquals("Assignment Extension", event.getName());
        assertEquals("2026-12-18", event.getDate());
        assertTrue(event.isCompleted());
    }

    @Test
    void testDeleteEvent() {
        // create event
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Appointment", "2026-12-15",
                "ID-Personal", false, false,
                null, null, null));

        // retrieve ID and delete event
        String id = dao.getAllEvents().get(0).getId();
        interactor.deleteEvent(id);

        // check successful deletion
        assertTrue(viewModel.isSuccessful());
        assertTrue(dao.getAllEvents().isEmpty());
    }

    @Test
    void testDeleteNonexistentEvent() {
        // attempt to delete missing event
        interactor.deleteEvent("invalid-id");

        // check failure message
        assertFalse(viewModel.isSuccessful());
        assertEquals("Event not found.", viewModel.getMessage());
    }

    @Test
    void testInvalidName() {
        // attempt to create event without name
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Event name is required.", viewModel.getMessage());
        assertTrue(dao.getAllEvents().isEmpty());
    }

    @Test
    void testInvalidDate() {
        // attempt to create event with invalid date
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-40",
                "CSC207", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Enter a valid date (YYYY-MM-DD).",
                viewModel.getMessage());
    }

    @Test
    void testInvalidWeight() {
        // weight exceeds 100 percent
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, true,
                150.0, 100.0, 85.0));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Weight must be between 0 and 100.",
                viewModel.getMessage());
    }

    @Test
    void testInvalidTotal() {
        // total marks must be positive
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, true,
                20.0, 0.0, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Total marks must be positive.",
                viewModel.getMessage());
    }

    @Test
    void testInvalidEarned() {
        // earned marks cannot be negative
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, true,
                20.0, 100.0, -5.0));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Earned marks cannot be negative.",
                viewModel.getMessage());
    }

    @Test
    void testGradedPersonalEvent() {
        // personal events cannot be graded
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Appointment", "2026-12-15",
                "ID-Personal", false, true,
                20.0, 100.0, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Personal events cannot be graded.",
                viewModel.getMessage());
    }

    @Test
    void testMissingCourse() {
        // no course selected
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                null, false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
    }

    @Test
    void testMissingDate() {
        // no date entered
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", null,
                "CSC207", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
    }

    @Test
    void testEditNonexistentEvent() {
        // attempt to edit an event that does not exist
        interactor.saveEvent(new ModifyCalendarInputData(
                "invalid-id", "Assignment", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Event not found.", viewModel.getMessage());
    }

    @Test
    void testLookupFailure() {
        // simulate database lookup failure
        dao = new InMemoryModifyCalendarDataAccess() {
            @Override
            public Optional<Event> findById(String eventId) {
                throw new IllegalStateException("Lookup failed");
            }
        };

        // connect interactor to failing DAO
        interactor = new ModifyCalendarInteractor(
                dao, new ModifyCalendarPresenter(viewModel));

        // attempt to edit event
        interactor.saveEvent(new ModifyCalendarInputData(
                "test-id", "Assignment", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        // check that error reaches viewmodel
        assertFalse(viewModel.isSuccessful());
        assertEquals("Lookup failed", viewModel.getMessage());
    }

    @Test
    void testSaveFailure() {
        // simulate database save failure
        dao = new InMemoryModifyCalendarDataAccess() {
            @Override
            public void add(Event event) {
                throw new IllegalStateException("Save failed");
            }
        };

        interactor = new ModifyCalendarInteractor(
                dao, new ModifyCalendarPresenter(viewModel));

        // attempt to create event
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        // check failure message
        assertFalse(viewModel.isSuccessful());
        assertEquals("Save failed", viewModel.getMessage());
    }

    @Test
    void testDeleteFailure() {
        // simulate database deletion failure
        dao = new InMemoryModifyCalendarDataAccess() {
            @Override
            public void delete(String eventId) {
                throw new IllegalStateException("Delete failed");
            }
        };

        interactor = new ModifyCalendarInteractor(
                dao, new ModifyCalendarPresenter(viewModel));

        // create event before attempting deletion
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        String id = dao.getAllEvents().get(0).getId();
        interactor.deleteEvent(id);

        // check failure message and preserved event
        assertFalse(viewModel.isSuccessful());
        assertEquals("Delete failed", viewModel.getMessage());
        assertEquals(1, dao.getAllEvents().size());
    }

    @Test
    void testNullName() {
        // missing name rather than empty name
        interactor.saveEvent(new ModifyCalendarInputData(
                null, null, "2026-12-15",
                "CSC207", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Event name is required.", viewModel.getMessage());
    }

    @Test
    void testBlankCourse() {
        // course is blank rather than null
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "", false, false,
                null, null, null));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Please select a course or Personal.",
                viewModel.getMessage());
    }

    @Test
    void testDeleteNullId() {
        // attempt deletion without an ID
        interactor.deleteEvent(null);

        assertFalse(viewModel.isSuccessful());
        assertEquals("Event not found.", viewModel.getMessage());
    }

    @Test
    void testOtherInvalidWeights() {
        // test missing, non-finite and negative weights
        Double[] weights = {null, Double.NaN, -5.0};

        for (Double weight : weights) {
            interactor.saveEvent(new ModifyCalendarInputData(
                    null, "Assignment", "2026-12-15",
                    "CSC207", false, true,
                    weight, 100.0, null));

            assertFalse(viewModel.isSuccessful());
            assertEquals("Weight must be between 0 and 100.",
                    viewModel.getMessage());
        }
    }

    @Test
    void testOtherInvalidTotals() {
        // test missing and non-finite totals
        Double[] totals = {null, Double.POSITIVE_INFINITY};

        for (Double total : totals) {
            interactor.saveEvent(new ModifyCalendarInputData(
                    null, "Assignment", "2026-12-15",
                    "CSC207", false, true,
                    20.0, total, null));

            assertFalse(viewModel.isSuccessful());
            assertEquals("Total marks must be positive.",
                    viewModel.getMessage());
        }
    }

    @Test
    void testNonFiniteEarned() {
        // earned marks must be finite
        interactor.saveEvent(new ModifyCalendarInputData(
                null, "Assignment", "2026-12-15",
                "CSC207", false, true,
                20.0, 100.0, Double.NaN));

        assertFalse(viewModel.isSuccessful());
        assertEquals("Earned marks cannot be negative.",
                viewModel.getMessage());
    }

    @Test
    void testMarkComplete() {
        dao.add(new Event("e1", "Reading", "2026-12-15", false, "CSC207", null));

        interactor.setCompleted("e1", true);
        assertTrue(viewModel.isSuccessful());
        assertTrue(dao.findById("e1").orElseThrow().isCompleted());

        interactor.setCompleted("e1", false);
        assertTrue(viewModel.isSuccessful());
        assertFalse(dao.findById("e1").orElseThrow().isCompleted());
    }

    @Test
    void testCannotUncompleteMarkedEvent() {
        dao.add(new Event("e1", "Quiz", "2026-12-15", true, "CSC207",
                new entities.GradeInfo(10.0, 10.0, 9.0)));

        interactor.setCompleted("e1", false);

        assertFalse(viewModel.isSuccessful());
        assertTrue(dao.findById("e1").orElseThrow().isCompleted());
    }

    @Test
    void testMarkCompleteMissingEvent() {
        interactor.setCompleted("missing", true);

        assertFalse(viewModel.isSuccessful());
        assertEquals("Event not found.", viewModel.getMessage());
    }
}
