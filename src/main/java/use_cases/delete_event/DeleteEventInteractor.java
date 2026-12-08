package use_cases.delete_event;

import java.util.Optional;

import entities.Event;
import use_cases.common.DataAccessException;

/**
 * Deletes a calendar event. The confirmation prompt is the view's responsibility; by the
 * time this runs the user has already agreed.
 */
public class DeleteEventInteractor implements DeleteEventInputBoundary {
    private final DeleteEventDataAccessInterface dataAccess;
    private final DeleteEventOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     */
    public DeleteEventInteractor(DeleteEventDataAccessInterface dataAccess, DeleteEventOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteEventInputData inputData) {
        final Optional<Event> existing = inputData.eventId() == null
                ? Optional.empty()
                : dataAccess.findById(inputData.eventId());
        if (existing.isEmpty()) {
            presenter.prepareFailView("Event not found.");
            return;
        }
        try {
            if (!dataAccess.delete(inputData.eventId())) {
                presenter.prepareFailView("Event could not be deleted.");
                return;
            }
            presenter.prepareSuccessView(
                    new DeleteEventOutputData(inputData.eventId(), existing.get().getName()));
        } catch (DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
