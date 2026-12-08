package use_cases.mark_complete;

/**
 * Input for the mark-complete use case.
 *
 * @param eventId   the event to update
 * @param completed the new completion state
 */
public record MarkCompleteInputData(String eventId, boolean completed) {
}
