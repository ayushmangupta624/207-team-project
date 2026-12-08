package use_cases.search;

import java.util.List;
import use_cases.filter_events.FilterEventsOutputBoundary;

/** Receives autocomplete suggestions and ordinary calendar filter results. */
public interface SearchEventsOutputBoundary extends FilterEventsOutputBoundary {
    void presentSuggestions(List<SearchSuggestion> suggestions);
}
