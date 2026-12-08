package use_cases.filter_events;

import java.util.Set;

import entities.Event;

/**
 * Strategy that keeps only events whose course is in a set of visible course ids.
 * Personal events are matched by {@link Event#PERSONAL_COURSE_ID}.
 */
public final class CourseFilter implements EventFilter {
    private final Set<String> visibleCourseIds;

    /**
     * Creates the filter.
     *
     * @param visibleCourseIds the course ids to keep (may include the personal pseudo-id)
     */
    public CourseFilter(Set<String> visibleCourseIds) {
        this.visibleCourseIds = Set.copyOf(visibleCourseIds);
    }

    @Override
    public boolean accepts(Event event) {
        return visibleCourseIds.contains(event.getCourseID());
    }
}
