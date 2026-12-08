package use_cases.edit_event;

/**
 * Result of successfully editing an event.
 *
 * @param eventId the id of the edited event
 * @param name    the event's (possibly new) name
 */
public record EditEventOutputData(String eventId, String name) {
}
