package use_cases.filter_events;

import java.util.Locale;

import entities.Event;

/**
 * Strategy that keeps events whose name contains a search phrase (case-insensitive).
 *
 * <p>This class was added after the course and category filters without modifying either
 * of them or the interactor: a concrete example of the Open/Closed Principle.</p>
 */
public final class SearchTextFilter implements EventFilter {
    private final String needle;

    /**
     * Creates the filter.
     *
     * @param searchText the phrase to look for; blank matches everything
     */
    public SearchTextFilter(String searchText) {
        this.needle = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean accepts(Event event) {
        return needle.isEmpty() || event.getName().toLowerCase(Locale.ROOT).contains(needle);
    }
}
