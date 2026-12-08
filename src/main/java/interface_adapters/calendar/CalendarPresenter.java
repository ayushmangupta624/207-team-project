package interface_adapters.calendar;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import entities.Course;
import entities.Event;
import entities.EventCategory;
import entities.GradeInfo;
import use_cases.add_event.AddEventOutputBoundary;
import use_cases.add_event.AddEventOutputData;
import use_cases.delete_event.DeleteEventOutputBoundary;
import use_cases.delete_event.DeleteEventOutputData;
import use_cases.edit_event.EditEventOutputBoundary;
import use_cases.edit_event.EditEventOutputData;
import use_cases.filter_events.FilterEventsOutputBoundary;
import use_cases.filter_events.FilterEventsOutputData;
import use_cases.load_calendar.LoadCalendarOutputBoundary;
import use_cases.load_calendar.LoadCalendarOutputData;
import use_cases.import_syllabus.ImportSyllabusOutputBoundary;
import use_cases.import_syllabus.ImportSyllabusOutputData;
import use_cases.search.SearchEventsOutputBoundary;
import use_cases.search.SearchSuggestion;
import use_cases.mark_complete.MarkCompleteOutputBoundary;
import use_cases.mark_complete.MarkCompleteOutputData;

/** Presents calendar use-case results as view-friendly state. */
public final class CalendarPresenter implements AddEventOutputBoundary, EditEventOutputBoundary,
        DeleteEventOutputBoundary, LoadCalendarOutputBoundary, FilterEventsOutputBoundary,
        ImportSyllabusOutputBoundary, SearchEventsOutputBoundary, MarkCompleteOutputBoundary {

    private final CalendarViewModel viewModel;
    private Runnable reloadAction = () -> { };

    /**
     * Creates the presenter.
     *
     * @param viewModel state to update
     */
    public CalendarPresenter(CalendarViewModel viewModel) {
        this.viewModel = viewModel;
    }

    /**
     * Sets the action used to reload current database contents after mutations.
     *
     * @param reloadAction callback that executes LoadCalendar
     */
    public void setReloadAction(Runnable reloadAction) {
        this.reloadAction = reloadAction;
    }

    @Override
    public void prepareSuccessView(AddEventOutputData outputData) {
        viewModel.getState().setMessage("Added “" + outputData.name() + "”.");
        reloadAction.run();
    }

    @Override
    public void prepareSuccessView(EditEventOutputData outputData) {
        viewModel.getState().setMessage("Updated “" + outputData.name() + "”.");
        reloadAction.run();
    }

    @Override
    public void prepareSuccessView(DeleteEventOutputData outputData) {
        viewModel.getState().setMessage("Deleted “" + outputData.name() + "”.");
        reloadAction.run();
    }

    @Override
    public void prepareSuccessView(LoadCalendarOutputData outputData) {
        final CalendarState state = viewModel.getState();
        state.setCourses(outputData.courses().stream().map(CalendarPresenter::toCourseDisplay).toList());
        final Map<String, CourseDisplay> courses = state.getCourses().stream()
                .collect(Collectors.toMap(CourseDisplay::id, course -> course));
        state.setEvents(toEventDisplays(outputData.events(), courses));
        state.setTotalEventCount(outputData.events().size());
        state.setSuggestions(List.of());
        state.setError(null);
        viewModel.notifyChanged();
    }

    @Override
    public void prepareSuccessView(FilterEventsOutputData outputData) {
        final Map<String, CourseDisplay> courses = viewModel.getState().getCourses().stream()
                .collect(Collectors.toMap(CourseDisplay::id, course -> course));
        viewModel.getState().setEvents(toEventDisplays(outputData.events(), courses));
        viewModel.getState().setTotalEventCount(outputData.totalCount());
        viewModel.notifyChanged();
    }

    @Override
    public void presentSuggestions(List<SearchSuggestion> suggestions) {
        viewModel.getState().setSuggestions(suggestions);
        viewModel.notifyChanged();
    }

    @Override
    public void prepareSuccessView(MarkCompleteOutputData outputData) {
        viewModel.getState().setMessage("Marked “" + outputData.name() + "” complete.");
        reloadAction.run();
    }

    @Override
    public void prepareSuccessView(ImportSyllabusOutputData outputData) {
        viewModel.getState().setMessage("Imported " + outputData.importedNames().size()
                + " syllabus event(s); skipped " + outputData.skippedLines() + " unrecognized line(s).");
        reloadAction.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setError(errorMessage);
        viewModel.notifyChanged();
    }

    private static CourseDisplay toCourseDisplay(Course course) {
        return new CourseDisplay(course.getId(), course.getCode(), course.getName(), course.getColourHex());
    }

    private static List<EventDisplay> toEventDisplays(List<Event> events,
                                                       Map<String, CourseDisplay> courses) {
        return events.stream().map(event -> toEventDisplay(event, courses)).toList();
    }

    private static EventDisplay toEventDisplay(Event event, Map<String, CourseDisplay> courses) {
        final CourseDisplay course = courses.get(event.getCourseID());
        final GradeInfo grade = event.getGrade().orElse(null);
        final Double earned = grade == null || !grade.isMarked() ? null : grade.getEarned();
        return new EventDisplay(event.getId(), event.getName(), event.getDate(), event.getCourseID(),
                course == null ? "Personal" : course.code(),
                course == null ? "#777777" : course.colourHex(), event.isCompleted(), grade != null,
                grade == null ? null : grade.getWeight(), grade == null ? null : grade.getTotal(), earned,
                EventCategory.categoriesOf(event).stream().map(EventCategory::getLabel).toList());
    }
}
