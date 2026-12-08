package use_cases.load_calendar;

/**
 * Input boundary for loading the saved calendar (courses and events) from storage.
 * It has no input data: it always loads everything.
 */
public interface LoadCalendarInputBoundary {

    /**
     * Loads all courses and events and hands them to the presenter.
     */
    void execute();
}
