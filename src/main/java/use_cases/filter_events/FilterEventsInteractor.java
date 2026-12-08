package use_cases.filter_events;

import java.util.List;

import entities.Event;
import use_cases.common.DataAccessException;

/**
 * Applies the user's filter settings to all stored events.
 *
 * <p>The settings are turned into a chain of {@link EventFilter} strategies; the loop that
 * applies them never needs to know which concrete filters exist.</p>
 */
public class FilterEventsInteractor implements FilterEventsInputBoundary {
    private final FilterEventsDataAccessInterface dataAccess;
    private final FilterEventsOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     */
    public FilterEventsInteractor(FilterEventsDataAccessInterface dataAccess,
                                  FilterEventsOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(FilterEventsInputData inputData) {
        final EventFilter filter = buildFilter(inputData);
        try {
            final List<Event> all = dataAccess.findAllEvents();
            final List<Event> visible = all.stream().filter(filter::accepts).toList();
            presenter.prepareSuccessView(new FilterEventsOutputData(visible, all.size()));
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not load events: " + ex.getMessage());
        }
    }

    /**
     * Composes the strategies that correspond to the given settings.
     *
     * @param inputData the settings
     * @return a single combined filter
     */
    static EventFilter buildFilter(FilterEventsInputData inputData) {
        EventFilter filter = EventFilter.ALL;
        if (inputData.visibleCourseIds() != null) {
            filter = filter.and(new CourseFilter(inputData.visibleCourseIds()));
        }
        if (inputData.category() != null) {
            filter = filter.and(new CategoryFilter(inputData.category()));
        }
        if (inputData.searchText() != null && !inputData.searchText().isBlank()) {
            filter = filter.and(new SearchTextFilter(inputData.searchText()));
        }
        return filter;
    }
}
