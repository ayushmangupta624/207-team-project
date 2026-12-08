package use_cases.mark_complete;

/**
 * Result of toggling an event's completion.
 *
 * @param eventId   the updated event
 * @param name      its name, for a confirmation message
 * @param completed the new state
 */
public record MarkCompleteOutputData(String eventId, String name, boolean completed) {
}
