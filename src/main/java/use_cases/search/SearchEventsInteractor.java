package use_cases.search;

import entities.Course;
import entities.Event;
import entities.EventCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import use_cases.common.DataAccessException;
import use_cases.filter_events.FilterEventsOutputData;
import use_cases.search.prefix.Autocompleter;
import use_cases.search.prefix.PrefixTreeConfiguration;
import use_cases.search.prefix.PrefixTreeFactory;
import use_cases.search.prefix.WeightedValue;

/** Builds weighted indexes and performs event autocomplete and exact suggestion selection. */
public final class SearchEventsInteractor implements SearchEventsInputBoundary {
    private static final String UNIQUE = "\u0000";
    private final SearchEventsDataAccessInterface dataAccess;
    private final SearchEventsOutputBoundary presenter;
    private final PrefixTreeConfiguration configuration;
    private final Autocompleter<String, String> titleLetters;
    private final Autocompleter<String, String> titleWords;
    private final Autocompleter<String, String> courseLetters;
    private final Autocompleter<String, String> categoryWords;
    private Map<String, Event> indexedEvents = Map.of();
    private Map<String, String> courseCodes = Map.of();

    public SearchEventsInteractor(SearchEventsDataAccessInterface dataAccess,
                                  SearchEventsOutputBoundary presenter,
                                  PrefixTreeConfiguration configuration) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.configuration = configuration;
        titleLetters = PrefixTreeFactory.create(configuration);
        titleWords = PrefixTreeFactory.create(configuration);
        courseLetters = PrefixTreeFactory.create(configuration);
        categoryWords = PrefixTreeFactory.create(configuration);
        rebuildIndex();
    }

    @Override
    public void rebuildIndex() {
        try {
            final List<Course> courses = dataAccess.findAllCourses();
            final List<Event> events = dataAccess.findAllEvents();
            final Map<String, String> codes = new HashMap<>();
            for (Course course : courses) {
                codes.put(course.getId(), course.getCode());
            }
            indexedEvents = new LinkedHashMap<>();
            courseCodes = Map.copyOf(codes);
            // Rebuild a fresh set of trees so updates cannot leave stale paths behind.
            clearIndexes();
            for (Event event : events) {
                indexedEvents.put(event.getId(), event);
                final double weight = event.isCompleted() ? 1.0 : 2.0;
                insert(titleLetters, event.getId(), weight, TextSanitizer.letters(event.getName()));
                for (String word : TextSanitizer.words(event.getName())) {
                    insert(titleWords, event.getId(), weight, TextSanitizer.letters(word));
                }
                final String courseCode = codes.getOrDefault(event.getCourseID(), "Personal");
                insert(courseLetters, event.getId(), weight, TextSanitizer.letters(courseCode));
                for (EventCategory category : EventCategory.categoriesOf(event)) {
                    for (String word : TextSanitizer.words(category.getLabel())) {
                        insert(categoryWords, event.getId(), weight, TextSanitizer.letters(word));
                    }
                }
            }
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not build event search index: " + ex.getMessage());
        }
    }

    @Override
    public void suggest(String text, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Suggestion limit must be positive.");
        }
        final String query = TextSanitizer.sanitize(text);
        if (query.isEmpty()) {
            presenter.presentSuggestions(List.of());
            return;
        }
        final Map<String, Double> matches = new HashMap<>();
        collect(matches, titleLetters, TextSanitizer.letters(query), limit);
        collect(matches, courseLetters, TextSanitizer.letters(query), limit);
        for (String word : TextSanitizer.words(query)) {
            collect(matches, titleWords, TextSanitizer.letters(word), limit);
            collect(matches, categoryWords, TextSanitizer.letters(word), limit);
        }
        final List<SearchSuggestion> suggestions = matches.entrySet().stream()
                .filter(entry -> indexedEvents.containsKey(entry.getKey()))
                .map(entry -> {
                    final Event event = indexedEvents.get(entry.getKey());
                    return new SearchSuggestion(event.getId(), event.getName(),
                            courseCodes.getOrDefault(event.getCourseID(), "Personal"),
                            event.getDate(), entry.getValue());
                })
                .sorted(Comparator.comparingDouble(SearchSuggestion::weight).reversed()
                        .thenComparing(SearchSuggestion::date).thenComparing(SearchSuggestion::title))
                .limit(limit).toList();
        presenter.presentSuggestions(suggestions);
    }

    @Override
    public void select(String eventId, Set<String> visibleCourseIds, EventCategory category) {
        try {
            final List<Event> all = dataAccess.findAllEvents();
            final List<Event> visible = all.stream()
                    .filter(event -> event.getId().equals(eventId))
                    .filter(event -> visibleCourseIds == null || visibleCourseIds.contains(event.getCourseID()))
                    .filter(event -> category == null || category.matches(event)).toList();
            presenter.prepareSuccessView(new FilterEventsOutputData(visible, all.size()));
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not search events: " + ex.getMessage());
        }
    }

    private void clearIndexes() {
        // Trees are replaced by clearing their only possible root through an empty-prefix removal.
        titleLetters.remove(List.of());
        titleWords.remove(List.of());
        courseLetters.remove(List.of());
        categoryWords.remove(List.of());
    }

    private static void insert(Autocompleter<String, String> tree, String eventId,
                               double weight, List<Integer> letters) {
        if (letters.isEmpty()) {
            return;
        }
        final List<String> path = new ArrayList<>(letters.size() + 1);
        letters.forEach(codePoint -> path.add(new String(Character.toChars(codePoint))));
        path.add(UNIQUE + eventId);
        tree.insert(eventId, weight, path);
    }

    private static void collect(Map<String, Double> matches, Autocompleter<String, String> tree,
                                List<Integer> letters, int limit) {
        if (letters.isEmpty()) {
            return;
        }
        final List<String> path = letters.stream()
                .map(codePoint -> new String(Character.toChars(codePoint))).toList();
        for (WeightedValue<String> result : tree.autocomplete(path, limit)) {
            matches.merge(result.value(), result.weight(), Math::max);
        }
    }
}
