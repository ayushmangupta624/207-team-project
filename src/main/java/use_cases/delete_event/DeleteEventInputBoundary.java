package use_cases.delete_event;

/**
 * Input boundary for deleting a calendar event.
 */
public interface DeleteEventInputBoundary {

    /**
     * Deletes the event if it exists.
     *
     * @param inputData the id of the event to delete
     */
    void execute(DeleteEventInputData inputData);
}
