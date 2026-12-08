package use_cases.mark_complete;

/**
 * Input boundary for marking an event complete or incomplete.
 */
public interface MarkCompleteInputBoundary {

    /**
     * Updates the completion state of an event.
     *
     * @param inputData the event id and desired state
     */
    void execute(MarkCompleteInputData inputData);
}
