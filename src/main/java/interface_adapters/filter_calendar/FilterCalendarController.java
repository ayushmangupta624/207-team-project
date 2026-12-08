package interface_adapters.filter_calendar;

import use_cases.filter_calendar.FilterCalendarInputBoundary;
import use_cases.filter_calendar.FilterCalendarInputData;

public class FilterCalendarController {

    private final FilterCalendarInputBoundary interactor;

    public FilterCalendarController(FilterCalendarInputBoundary interactor) {
        this.interactor = interactor;
    }

    // courseId is null for all courses; text is blank to match every name
    public void filter(String courseId, boolean hideCompleted, String text) {
        interactor.execute(new FilterCalendarInputData(courseId, hideCompleted, text));
    }
}
