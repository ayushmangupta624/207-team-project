package use_cases.delete_event;

/**
 * Result of successfully deleting an event.
 *
 * @param eventId the id of the removed event
 * @param name    the name it had, for a confirmation message
 */
public record DeleteEventOutputData(String eventId, String name) {
}
