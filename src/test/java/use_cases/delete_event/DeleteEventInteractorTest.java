package use_cases.delete_event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import entities.Event;

class DeleteEventInteractorTest {

    @Test
    void deletesAnExistingEventAndReportsItsName() {
        final FakeDataAccess data = new FakeDataAccess();
        final ResultCapture presenter = new ResultCapture();

        new DeleteEventInteractor(data, presenter).execute(new DeleteEventInputData("e1"));

        assertNull(data.event);
        assertEquals("Lab", presenter.success.name());
        assertNull(presenter.error);
    }

    @Test
    void reportsWhenTheEventDoesNotExist() {
        final FakeDataAccess data = new FakeDataAccess();
        data.event = null;
        final ResultCapture presenter = new ResultCapture();

        new DeleteEventInteractor(data, presenter).execute(new DeleteEventInputData("missing"));

        assertNull(presenter.success);
        assertEquals("Event not found.", presenter.error);
    }

    private static final class FakeDataAccess implements DeleteEventDataAccessInterface {
        private Event event = new Event("e1", "Lab", "2026-12-10", false, "207", null);
        @Override public Optional<Event> findById(String eventId) {
            return event != null && event.getId().equals(eventId) ? Optional.of(event) : Optional.empty();
        }
        @Override public boolean delete(String eventId) {
            if (event == null || !event.getId().equals(eventId)) {
                return false;
            }
            event = null;
            return true;
        }
    }

    private static final class ResultCapture implements DeleteEventOutputBoundary {
        private DeleteEventOutputData success;
        private String error;
        @Override public void prepareSuccessView(DeleteEventOutputData result) { success = result; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
