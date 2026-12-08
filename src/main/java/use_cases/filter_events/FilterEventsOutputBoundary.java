package use_cases.filter_events;

/**
 * Output boundary for the filter-events use case.
 */
public interface FilterEventsOutputBoundary {

    /**
     * Called with the events that passed the filters.
     *
     * @param outputData the visible events
     */
    void prepareSuccessView(FilterEventsOutputData outputData);

    /**
     * Called when storage could not be read.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
