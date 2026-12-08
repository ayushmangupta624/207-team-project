package use_cases.edit_event;

/**
 * Output boundary for editing a calendar event.
 */
public interface EditEventOutputBoundary {

    /**
     * Called when the event was updated.
     *
     * @param outputData details of the edited event
     */
    void prepareSuccessView(EditEventOutputData outputData);

    /**
     * Called when the input was invalid, the event no longer exists, or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
