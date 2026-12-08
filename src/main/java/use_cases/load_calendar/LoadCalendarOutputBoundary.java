package use_cases.load_calendar;

/**
 * Output boundary for loading the calendar.
 */
public interface LoadCalendarOutputBoundary {

    /**
     * Called with everything that was loaded.
     *
     * @param outputData the courses and events
     */
    void prepareSuccessView(LoadCalendarOutputData outputData);

    /**
     * Called when storage could not be read.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
