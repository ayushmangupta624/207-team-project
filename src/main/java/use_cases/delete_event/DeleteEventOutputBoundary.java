package use_cases.delete_event;

/**
 * Output boundary for deleting a calendar event.
 */
public interface DeleteEventOutputBoundary {

    /**
     * Called when the event was removed.
     *
     * @param outputData details of the removed event
     */
    void prepareSuccessView(DeleteEventOutputData outputData);

    /**
     * Called when the event did not exist or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
