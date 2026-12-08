package use_cases.add_event;

/**
 * Result of successfully adding an event.
 *
 * @param eventId the id assigned to the new event
 * @param name    the event's name, for a confirmation message
 */
public record AddEventOutputData(String eventId, String name) {
}
