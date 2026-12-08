package use_cases.search;

import entities.EventCategory;
import java.util.Set;

/** Search operations exposed to the calendar controller. */
public interface SearchEventsInputBoundary {
    void suggest(String text, int limit);
    void select(String eventId, Set<String> visibleCourseIds, EventCategory category);
    void rebuildIndex();
}
