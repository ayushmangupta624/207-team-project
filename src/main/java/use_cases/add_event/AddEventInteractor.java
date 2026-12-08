package use_cases.add_event;

import java.util.Optional;
import java.util.UUID;

import entities.Event;
import use_cases.common.DataAccessException;
import use_cases.common.EventValidator;

/**
 * Adds a new calendar event after validating the user's input.
 *
 * <p>Depends only on the {@link AddEventDataAccessInterface} and
 * {@link AddEventOutputBoundary} abstractions (Dependency Inversion); the concrete SQLite
 * DAO and Swing presenter are injected by the app builder.</p>
 */
public class AddEventInteractor implements AddEventInputBoundary {
    private final AddEventDataAccessInterface dataAccess;
    private final AddEventOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     */
    public AddEventInteractor(AddEventDataAccessInterface dataAccess, AddEventOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AddEventInputData inputData) {
        final boolean courseExists = !EventValidator.isPersonal(inputData.fields().courseId())
                && dataAccess.courseExists(inputData.fields().courseId());
        final Optional<String> error = EventValidator.validate(inputData.fields(), courseExists);
        if (error.isPresent()) {
            presenter.prepareFailView(error.get());
            return;
        }
        try {
            final Event event = EventValidator.build(UUID.randomUUID().toString(), inputData.fields());
            dataAccess.save(event);
            presenter.prepareSuccessView(new AddEventOutputData(event.getId(), event.getName()));
        } catch (IllegalArgumentException | DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
