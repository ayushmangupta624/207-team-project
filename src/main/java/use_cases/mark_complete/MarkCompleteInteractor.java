package use_cases.mark_complete;

import java.util.Optional;

import entities.Event;
import use_cases.common.DataAccessException;

/**
 * Marks an event as completed or not. Business rule: a graded event that already has a
 * mark cannot be un-completed; the entity enforces this and the interactor reports it.
 */
public class MarkCompleteInteractor implements MarkCompleteInputBoundary {
    private final MarkCompleteDataAccessInterface dataAccess;
    private final MarkCompleteOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     */
    public MarkCompleteInteractor(MarkCompleteDataAccessInterface dataAccess,
                                  MarkCompleteOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(MarkCompleteInputData inputData) {
        final Optional<Event> found = inputData.eventId() == null
                ? Optional.empty()
                : dataAccess.findById(inputData.eventId());
        if (found.isEmpty()) {
            presenter.prepareFailView("Event not found.");
            return;
        }
        final Event event = found.get();
        try {
            event.markCompleted(inputData.completed());
            dataAccess.save(event);
            presenter.prepareSuccessView(
                    new MarkCompleteOutputData(event.getId(), event.getName(), event.isCompleted()));
        } catch (IllegalArgumentException | DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
