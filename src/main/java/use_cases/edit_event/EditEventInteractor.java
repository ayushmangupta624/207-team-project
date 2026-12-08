package use_cases.edit_event;

import java.util.Optional;

import entities.Event;
import use_cases.common.DataAccessException;
import use_cases.common.EventValidator;

/**
 * Replaces an existing calendar event with new, validated values. Handles the switch
 * between graded and ungraded correctly because the entity is rebuilt from scratch rather
 * than mutated field by field.
 */
public class EditEventInteractor implements EditEventInputBoundary {
    private final EditEventDataAccessInterface dataAccess;
    private final EditEventOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     */
    public EditEventInteractor(EditEventDataAccessInterface dataAccess, EditEventOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(EditEventInputData inputData) {
        if (inputData.eventId() == null || dataAccess.findById(inputData.eventId()).isEmpty()) {
            presenter.prepareFailView("Event not found.");
            return;
        }
        final boolean courseExists = !EventValidator.isPersonal(inputData.fields().courseId())
                && dataAccess.courseExists(inputData.fields().courseId());
        final Optional<String> error = EventValidator.validate(inputData.fields(), courseExists);
        if (error.isPresent()) {
            presenter.prepareFailView(error.get());
            return;
        }
        try {
            final Event event = EventValidator.build(inputData.eventId(), inputData.fields());
            dataAccess.save(event);
            presenter.prepareSuccessView(new EditEventOutputData(event.getId(), event.getName()));
        } catch (IllegalArgumentException | DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
