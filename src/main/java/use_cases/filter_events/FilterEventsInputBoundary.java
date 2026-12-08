package use_cases.filter_events;

/**
 * Input boundary for filtering the calendar by course, category and search text.
 */
public interface FilterEventsInputBoundary {

    /**
     * Loads all events and reports those that pass the given settings.
     *
     * @param inputData the active filter settings
     */
    void execute(FilterEventsInputData inputData);
}
