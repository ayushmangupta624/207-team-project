package use_cases.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Course;
import entities.Event;
import entities.EventCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import use_cases.common.DataAccessException;
import use_cases.filter_events.FilterEventsOutputData;
import use_cases.search.prefix.PrefixTreeConfiguration;

class SearchEventsInteractorTest {
    @Test
    void searchesCourseCodesAndSelectsOneExactEventWithFilters() {
        for (PrefixTreeConfiguration.Mode mode : PrefixTreeConfiguration.Mode.values()) {
            final FakeData data = new FakeData();
            final FakePresenter presenter = new FakePresenter();
            final SearchEventsInteractor search = new SearchEventsInteractor(data, presenter,
                    new PrefixTreeConfiguration(mode));
            search.suggest("csc2", 10);
            assertEquals(Set.of("first", "second"), presenter.suggestions.stream()
                    .map(SearchSuggestion::eventId).collect(java.util.stream.Collectors.toSet()));
            search.select("first", Set.of("course-207"), null);
            assertEquals(List.of("first"), ids(presenter.results.events()));
            search.select("first", Set.of("course-236"), null);
            assertTrue(presenter.results.events().isEmpty());
            search.select("first", Set.of("course-207"), EventCategory.UPCOMING);
            assertEquals(List.of("first"), ids(presenter.results.events()));
            search.select("first", Set.of("course-207"), EventCategory.MARKED);
            assertTrue(presenter.results.events().isEmpty());
        }
    }

    @Test
    void rebuildDropsDeletedEventsAndReindexesChangedTitles() {
        final FakeData data = new FakeData();
        final FakePresenter presenter = new FakePresenter();
        final SearchEventsInteractor search = new SearchEventsInteractor(data, presenter,
                new PrefixTreeConfiguration(PrefixTreeConfiguration.Mode.COMPRESSED));
        data.events.removeFirst();
        data.events.add(new Event("third", "Lab Report", "2026-12-10", false,
                "course-207", null));
        search.rebuildIndex();
        search.suggest("csc2", 10);
        assertEquals(List.of("second", "third"), presenter.suggestions.stream()
                .map(SearchSuggestion::eventId).sorted().toList());
        search.suggest("lab", 10);
        assertEquals(List.of("third"), presenter.suggestions.stream().map(SearchSuggestion::eventId).toList());
        search.suggest("essay", 10);
        assertTrue(presenter.suggestions.isEmpty());
    }

    private static List<String> ids(List<Event> events) {
        return events.stream().map(Event::getId).toList();
    }

    private static final class FakeData implements SearchEventsDataAccessInterface {
        private final List<Course> courses = List.of(
                new Course("course-207", "CSC207H1", "Software", "#3568A8"),
                new Course("course-236", "CSC236H1", "Theory", "#aa3355"));
        private final List<Event> events = new ArrayList<>(List.of(
                new Event("first", "Essay", "2026-12-09", false, "course-207", null),
                new Event("second", "Quiz", "2026-12-10", false, "course-236", null),
                new Event("personal", "Dentist", "2026-12-11", false, null, null)));

        @Override public List<Course> findAllCourses() throws DataAccessException { return courses; }
        @Override public List<Event> findAllEvents() throws DataAccessException { return List.copyOf(events); }
    }

    private static final class FakePresenter implements SearchEventsOutputBoundary {
        private List<SearchSuggestion> suggestions = List.of();
        private FilterEventsOutputData results = new FilterEventsOutputData(List.of(), 0);

        @Override public void presentSuggestions(List<SearchSuggestion> values) { suggestions = values; }
        @Override public void prepareSuccessView(FilterEventsOutputData values) { results = values; }
        @Override public void prepareFailView(String message) { throw new AssertionError(message); }
    }
}
