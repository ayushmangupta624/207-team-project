package use_cases.filter_events;

import entities.Event;
import entities.EventCategory;

/**
 * Strategy that keeps only events in a given {@link EventCategory}
 * (academic / personal / marked / not marked / completed / to do).
 */
public final class CategoryFilter implements EventFilter {
    private final EventCategory category;

    /**
     * Creates the filter.
     *
     * @param category the category to keep
     */
    public CategoryFilter(EventCategory category) {
        this.category = category;
    }

    @Override
    public boolean accepts(Event event) {
        return category.matches(event);
    }
}
