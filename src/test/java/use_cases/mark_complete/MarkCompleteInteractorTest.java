package use_cases.mark_complete;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Event;
import entities.GradeInfo;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MarkCompleteInteractorTest {
    @Test
    void persistsCompletionAndReturnsUpdatedEvent() {
        final FakeStore store = new FakeStore(new Event("event-1", "Lab", "2026-12-08",
                false, "course-1", null));
        final Capture capture = new Capture();

        new MarkCompleteInteractor(store, capture).execute(new MarkCompleteInputData("event-1", true));

        assertTrue(store.saved);
        assertTrue(store.event.isCompleted());
        assertEquals("event-1", capture.result.eventId());
        assertTrue(capture.result.completed());
        assertNull(capture.error);
    }

    @Test
    void reportsMissingEventsAndMarkedGradesCannotBeUncompleted() {
        final Capture missing = new Capture();
        new MarkCompleteInteractor(new FakeStore(null), missing)
                .execute(new MarkCompleteInputData("missing", true));
        assertEquals("Event not found.", missing.error);

        final Event marked = new Event("marked", "Quiz", "2026-12-08", true,
                "course-1", new GradeInfo(10.0, 10.0, 9.0));
        final Capture rejected = new Capture();
        final FakeStore markedStore = new FakeStore(marked);
        new MarkCompleteInteractor(markedStore, rejected)
                .execute(new MarkCompleteInputData("marked", false));
        assertEquals("Marked events cannot be uncompleted.", rejected.error);
        assertFalse(markedStore.saved);
    }

    private static final class FakeStore implements MarkCompleteDataAccessInterface {
        private final Event event;
        private boolean saved;
        private FakeStore(Event event) { this.event = event; }
        @Override public Optional<Event> findById(String eventId) {
            return event != null && eventId.equals(event.getId()) ? Optional.of(event) : Optional.empty();
        }
        @Override public void save(Event value) { saved = true; }
    }

    private static final class Capture implements MarkCompleteOutputBoundary {
        private MarkCompleteOutputData result;
        private String error;
        @Override public void prepareSuccessView(MarkCompleteOutputData outputData) { result = outputData; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
