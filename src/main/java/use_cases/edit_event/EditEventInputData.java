package use_cases.edit_event;

import use_cases.common.EventFields;

/**
 * Input for the edit-event use case.
 *
 * @param eventId the id of the event being edited
 * @param fields  the new values entered by the user
 */
public record EditEventInputData(String eventId, EventFields fields) {
}
