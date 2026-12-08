package use_cases.add_event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import entities.Event;
import use_cases.common.EventFields;

class AddEventInteractorTest {

    @Test
    void savesAValidatedGradedEvent() {
        final FakeDataAccess data = new FakeDataAccess();
        final ResultCapture presenter = new ResultCapture();
        final AddEventInteractor interactor = new AddEventInteractor(data, presenter);

        interactor.execute(new AddEventInputData(
                new EventFields("Midterm", "2026-12-12", "207", true, 20.0, 50.0, null, false)));

        assertNotNull(data.event);
        assertEquals("Midterm", data.event.getName());
        assertEquals(20.0, data.event.getGrade().orElseThrow().getWeight());
        assertNotNull(presenter.success);
        assertNull(presenter.error);
    }

    @Test
    void reportsInvalidInputWithoutSaving() {
        final FakeDataAccess data = new FakeDataAccess();
        final ResultCapture presenter = new ResultCapture();

        new AddEventInteractor(data, presenter).execute(new AddEventInputData(
                EventFields.ungraded(" ", "2026-12-12", "207", false)));

        assertNull(data.event);
        assertNull(presenter.success);
        assertEquals("Event name is required.", presenter.error);
    }

    private static final class FakeDataAccess implements AddEventDataAccessInterface {
        private Event event;
        @Override public boolean courseExists(String courseId) { return "207".equals(courseId); }
        @Override public void save(Event saved) { event = saved; }
    }

    private static final class ResultCapture implements AddEventOutputBoundary {
        private AddEventOutputData success;
        private String error;
        @Override public void prepareSuccessView(AddEventOutputData result) { success = result; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
