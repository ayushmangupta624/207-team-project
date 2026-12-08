package use_cases.add_event;

import use_cases.common.EventFields;

/**
 * Input for the add-event use case.
 *
 * @param fields the values entered by the user
 */
public record AddEventInputData(EventFields fields) {
}
