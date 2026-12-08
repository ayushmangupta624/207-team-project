package interface_adapters.calendar;

/** Receives notifications when the calendar view state changes. */
@FunctionalInterface
public interface CalendarViewModelListener {
    /** Called after the displayed calendar state changes. */
    void calendarChanged();
}
