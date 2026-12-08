package use_cases.filter_events;

import entities.Event;

/**
 * <b>Strategy</b> interface for deciding whether an event should be shown.
 *
 * <p>The {@link FilterEventsInteractor} only ever talks to this interface, so a new way of
 * filtering (by week, by keyword, by weight...) is added by writing one new class and
 * composing it in; no existing class changes (Open/Closed Principle).</p>
 */
@FunctionalInterface
public interface EventFilter {

    /** A filter that accepts everything. */
    EventFilter ALL = event -> true;

    /**
     * Decides whether an event passes the filter.
     *
     * @param event the event to test
     * @return true to keep it
     */
    boolean accepts(Event event);

    /**
     * Combines this filter with another; both must accept.
     *
     * @param other the second filter
     * @return a filter requiring both
     */
    default EventFilter and(EventFilter other) {
        return event -> this.accepts(event) && other.accepts(event);
    }
}
