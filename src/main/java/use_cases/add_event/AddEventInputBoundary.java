package use_cases.add_event;

/**
 * Input boundary for adding a calendar event.
 */
public interface AddEventInputBoundary {

    /**
     * Validates the input and stores a new event.
     *
     * @param inputData the values entered by the user
     */
    void execute(AddEventInputData inputData);
}
