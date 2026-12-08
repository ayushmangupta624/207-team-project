package use_cases.add_event;

/**
 * Output boundary for adding a calendar event.
 */
public interface AddEventOutputBoundary {

    /**
     * Called when the event was stored.
     *
     * @param outputData details of the new event
     */
    void prepareSuccessView(AddEventOutputData outputData);

    /**
     * Called when the input was invalid or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
