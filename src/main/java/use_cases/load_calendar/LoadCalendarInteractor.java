package use_cases.load_calendar;

import use_cases.common.DataAccessException;

/**
 * Loads every course and event from storage. Run once at startup (so the calendar is
 * never empty after a restart) and again whenever courses change.
 */
public class LoadCalendarInteractor implements LoadCalendarInputBoundary {
    private final LoadCalendarDataAccessInterface dataAccess;
    private final LoadCalendarOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where courses and events are stored
     * @param presenter  where results are reported
     */
    public LoadCalendarInteractor(LoadCalendarDataAccessInterface dataAccess,
                                  LoadCalendarOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        try {
            presenter.prepareSuccessView(
                    new LoadCalendarOutputData(dataAccess.findAllCourses(), dataAccess.findAllEvents()));
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not load saved data: " + ex.getMessage());
        }
    }
}
