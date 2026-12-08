package use_cases.filter_events;

import java.util.List;

import entities.Event;

/**
 * The events that passed the active filters.
 *
 * @param events     the visible events, ordered by date
 * @param totalCount how many events exist before filtering (for "showing X of Y" labels)
 */
public record FilterEventsOutputData(List<Event> events, int totalCount) {
}
