package use_cases.mark_complete;

/**
 * Output boundary for the mark-complete use case.
 */
public interface MarkCompleteOutputBoundary {

    /**
     * Called when the completion state was saved.
     *
     * @param outputData the updated event
     */
    void prepareSuccessView(MarkCompleteOutputData outputData);

    /**
     * Called when the event was not found, the change is not allowed, or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
