package use_cases.filter_calendar;

import entities.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Chooses which events the calendar shows: by course (or personal), completion, and name. */
public class FilterCalendarInteractor implements FilterCalendarInputBoundary {

    private final FilterCalendarDataAccessInterface dataAccess;
    private final FilterCalendarOutputBoundary presenter;

    public FilterCalendarInteractor(FilterCalendarDataAccessInterface dataAccess,
                                    FilterCalendarOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(FilterCalendarInputData inputData) {
        String text = inputData.getText() == null ? "" : inputData.getText().trim().toLowerCase(Locale.ROOT);
        List<Event> shown = new ArrayList<>();
        for (Event event : dataAccess.getAllEvents()) {
            if (inputData.getCourseId() != null && !inputData.getCourseId().equals(event.getCourseID())) {
                continue;
            }
            if (inputData.isHideCompleted() && event.isCompleted()) {
                continue;
            }
            if (!event.getName().toLowerCase(Locale.ROOT).contains(text)) {
                continue;
            }
            shown.add(event);
        }
        presenter.prepareView(new FilterCalendarOutputData(shown));
    }
}
