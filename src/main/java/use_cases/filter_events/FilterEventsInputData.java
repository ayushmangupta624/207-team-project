package use_cases.filter_events;

import java.util.Set;

import entities.EventCategory;

/**
 * The user's current filter settings.
 *
 * @param visibleCourseIds course ids whose events should be shown; {@code null} means all
 * @param category         category to restrict to; {@code null} means all
 * @param searchText       phrase the event name must contain; blank or {@code null} means all
 */
public record FilterEventsInputData(Set<String> visibleCourseIds,
                                    EventCategory category,
                                    String searchText) {

    /**
     * Settings that show every event.
     *
     * @return an unrestricted filter input
     */
    public static FilterEventsInputData showAll() {
        return new FilterEventsInputData(null, null, null);
    }
}
