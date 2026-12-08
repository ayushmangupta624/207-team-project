package interface_adapters.filter_calendar;

import interface_adapters.calendar.CalendarViewModel;
import use_cases.filter_calendar.FilterCalendarOutputBoundary;
import use_cases.filter_calendar.FilterCalendarOutputData;

/** Puts the filtered events into the calendar's view model. */
public class FilterCalendarPresenter implements FilterCalendarOutputBoundary {

    private final CalendarViewModel calendarViewModel;

    public FilterCalendarPresenter(CalendarViewModel calendarViewModel) {
        this.calendarViewModel = calendarViewModel;
    }

    @Override
    public void prepareView(FilterCalendarOutputData outputData) {
        calendarViewModel.setEvents(outputData.getEvents());
    }
}
