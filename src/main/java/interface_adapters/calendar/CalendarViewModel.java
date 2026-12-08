package interface_adapters.calendar;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Holds the event counts needed by the month grid while it is being interacted with.
 * The persistence-backed calendar flow will supply stored events in the next phase.
 */
public class CalendarViewModel {
    private final Map<String, Integer> eventCounts = new HashMap<>();
    // compatibility with the event modification preview
    public void setEvents(List<entities.Event> events) {
        state.setEvents(events.stream().map(event -> {
            var grade = event.getGrade().orElse(null);
            return new EventDisplay(
                event.getId(), event.getName(), event.getDate(),
                event.getCourseID(), event.getCourseID(), "#3568A8",
                event.isCompleted(), event.isGraded(),
                grade == null ? null : grade.getWeight(),
                grade == null ? null : grade.getTotal(),
                grade == null ? null : grade.getEarned(),
                List.of());
        }).toList());
        notifyChanged();
    }

    private final CalendarState state = new CalendarState();
    private final List<CalendarViewModelListener> listeners = new ArrayList<>();

    /** @return the state displayed by calendar screens */
    public CalendarState getState() {
        return state;
    }

    /**
     * Adds a view that should refresh when calendar state changes.
     *
     * @param listener the view
     */
    public void addListener(CalendarViewModelListener listener) {
        listeners.add(listener);
    }

    /** Notifies views that calendar data or its status message changed. */
    public void notifyChanged() {
        for (CalendarViewModelListener listener : List.copyOf(listeners)) {
            listener.calendarChanged();
        }
    }

    /**
     * Returns how many events are shown on a date.
     *
     * @param date ISO date
     * @return number of events
     */
    public int eventCount(String date) {
        final long persistedCount = state.getEvents().stream().filter(event -> event.date().equals(date)).count();
        return persistedCount == 0 ? eventCounts.getOrDefault(date, 0) : (int) persistedCount;
    }

    /**
     * Adds one event count for a date.
     *
     * @param date ISO date
     */
    public void addEvent(String date) {
        eventCounts.merge(date, 1, Integer::sum);
    }

    /**
     * Removes one event count for a date, if present.
     *
     * @param date ISO date
     */
    public void removeEvent(String date) {
        eventCounts.computeIfPresent(date, (key, count) -> count > 1 ? count - 1 : null);
    }
}
