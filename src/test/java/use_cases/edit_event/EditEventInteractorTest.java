package use_cases.edit_event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import entities.Event;
import entities.GradeInfo;
import use_cases.common.EventFields;

class EditEventInteractorTest {

    @Test
    void replacesTheStoredEventAndSupportsChangingGradedToUngraded() {
        final FakeDataAccess data = new FakeDataAccess();
        final ResultCapture presenter = new ResultCapture();

        new EditEventInteractor(data, presenter).execute(new EditEventInputData("e1",
                EventFields.ungraded("Revised title", "2026-12-15", "207", false)));

        assertEquals("e1", data.event.getId());
        assertEquals("Revised title", data.event.getName());
        assertFalse(data.event.isGraded());
        assertNotNull(presenter.success);
        assertNull(presenter.error);
    }

    @Test
    void rejectsAnUnknownEvent() {
        final FakeDataAccess data = new FakeDataAccess();
        data.event = null;
        final ResultCapture presenter = new ResultCapture();

        new EditEventInteractor(data, presenter).execute(new EditEventInputData("missing",
                EventFields.ungraded("Changed", "2026-12-15", "207", false)));

        assertNull(presenter.success);
        assertEquals("Event not found.", presenter.error);
    }

    private static final class FakeDataAccess implements EditEventDataAccessInterface {
        private Event event = new Event("e1", "Old", "2026-12-10", false, "207",
                new GradeInfo(15.0, 50.0, null));
        @Override public boolean courseExists(String courseId) { return "207".equals(courseId); }
        @Override public Optional<Event> findById(String eventId) {
            return event != null && event.getId().equals(eventId) ? Optional.of(event) : Optional.empty();
        }
        @Override public void save(Event replacement) { event = replacement; }
    }

    private static final class ResultCapture implements EditEventOutputBoundary {
        private EditEventOutputData success;
        private String error;
        @Override public void prepareSuccessView(EditEventOutputData result) { success = result; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
