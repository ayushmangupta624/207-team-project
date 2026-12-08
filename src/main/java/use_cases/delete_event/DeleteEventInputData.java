package use_cases.delete_event;

/**
 * Input for the delete-event use case.
 *
 * @param eventId the id of the event to delete
 */
public record DeleteEventInputData(String eventId) {
}
