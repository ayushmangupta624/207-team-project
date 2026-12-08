package use_cases.edit_event;

/**
 * Input boundary for editing an existing calendar event.
 */
public interface EditEventInputBoundary {

    /**
     * Validates the input and replaces the stored event.
     *
     * @param inputData the event id and the new values
     */
    void execute(EditEventInputData inputData);
}
