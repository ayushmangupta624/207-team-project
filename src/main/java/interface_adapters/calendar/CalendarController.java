package interface_adapters.calendar;

import java.util.Set;

import entities.EventCategory;
import use_cases.add_event.AddEventInputBoundary;
import use_cases.add_event.AddEventInputData;
import use_cases.common.EventFields;
import use_cases.delete_event.DeleteEventInputBoundary;
import use_cases.delete_event.DeleteEventInputData;
import use_cases.edit_event.EditEventInputBoundary;
import use_cases.edit_event.EditEventInputData;
import use_cases.filter_events.FilterEventsInputBoundary;
import use_cases.filter_events.FilterEventsInputData;
import use_cases.load_calendar.LoadCalendarInputBoundary;
import use_cases.import_syllabus.ConfirmSyllabusImportInputData;
import use_cases.import_syllabus.SyllabusImportInputBoundary;
import use_cases.import_syllabus.SyllabusImportResult;
import use_cases.import_syllabus.SyllabusPreview;
import use_cases.import_syllabus.SyllabusSourceRequest;
import use_cases.search.SearchEventsInputBoundary;
import use_cases.mark_complete.MarkCompleteInputBoundary;
import use_cases.mark_complete.MarkCompleteInputData;

/** Routes calendar actions from the views to their use-case boundaries. */
public final class CalendarController {
    private final AddEventInputBoundary addEvent;
    private final EditEventInputBoundary editEvent;
    private final DeleteEventInputBoundary deleteEvent;
    private final LoadCalendarInputBoundary loadCalendar;
    private final FilterEventsInputBoundary filterEvents;
    private final SyllabusImportInputBoundary syllabusImport;
    private final SearchEventsInputBoundary searchEvents;
    private final MarkCompleteInputBoundary markComplete;

    /**
     * Creates the controller with the required use-case boundaries.
     */
    public CalendarController(AddEventInputBoundary addEvent,
                              EditEventInputBoundary editEvent,
                              DeleteEventInputBoundary deleteEvent,
                              LoadCalendarInputBoundary loadCalendar,
                              FilterEventsInputBoundary filterEvents) {
        this(addEvent, editEvent, deleteEvent, loadCalendar, filterEvents, null, null, null);
    }

    /** Creates the controller with optional syllabus import support. */
    public CalendarController(AddEventInputBoundary addEvent,
                              EditEventInputBoundary editEvent,
                              DeleteEventInputBoundary deleteEvent,
                              LoadCalendarInputBoundary loadCalendar,
                              FilterEventsInputBoundary filterEvents,
                              SyllabusImportInputBoundary syllabusImport) {
        this(addEvent, editEvent, deleteEvent, loadCalendar, filterEvents, syllabusImport, null, null);
    }

    /** Creates the controller with optional syllabus and prefix-search support. */
    public CalendarController(AddEventInputBoundary addEvent,
                              EditEventInputBoundary editEvent,
                              DeleteEventInputBoundary deleteEvent,
                              LoadCalendarInputBoundary loadCalendar,
                              FilterEventsInputBoundary filterEvents,
                              SyllabusImportInputBoundary syllabusImport,
                              SearchEventsInputBoundary searchEvents) {
        this(addEvent, editEvent, deleteEvent, loadCalendar, filterEvents, syllabusImport,
                searchEvents, null);
    }

    /** Creates the controller with optional syllabus, search, and completion support. */
    public CalendarController(AddEventInputBoundary addEvent,
                              EditEventInputBoundary editEvent,
                              DeleteEventInputBoundary deleteEvent,
                              LoadCalendarInputBoundary loadCalendar,
                              FilterEventsInputBoundary filterEvents,
                              SyllabusImportInputBoundary syllabusImport,
                              SearchEventsInputBoundary searchEvents,
                              MarkCompleteInputBoundary markComplete) {
        this.addEvent = addEvent;
        this.editEvent = editEvent;
        this.deleteEvent = deleteEvent;
        this.loadCalendar = loadCalendar;
        this.filterEvents = filterEvents;
        this.syllabusImport = syllabusImport;
        this.searchEvents = searchEvents;
        this.markComplete = markComplete;
    }

    public void load() {
        loadCalendar.execute();
        if (searchEvents != null) {
            searchEvents.rebuildIndex();
        }
    }

    public void add(EventFields fields) {
        addEvent.execute(new AddEventInputData(fields));
    }

    public void edit(String eventId, EventFields fields) {
        editEvent.execute(new EditEventInputData(eventId, fields));
    }

    public void delete(String eventId) {
        deleteEvent.execute(new DeleteEventInputData(eventId));
    }

    /** Marks a selected event complete using the dedicated completion use case. */
    public void markComplete(String eventId) {
        if (markComplete != null) {
            markComplete.execute(new MarkCompleteInputData(eventId, true));
        }
    }

    public void filter(Set<String> visibleCourses, EventCategory category, String searchText) {
        filterEvents.execute(new FilterEventsInputData(visibleCourses, category, searchText));
    }

    /** Requests ranked autocomplete suggestions when prefix search is configured. */
    public void suggest(String text, int limit) {
        if (searchEvents != null) {
            searchEvents.suggest(text, limit);
        }
    }

    /** Applies the ordinary course/category filters to a selected event id. */
    public void selectSuggestion(String eventId, Set<String> visibleCourses, EventCategory category) {
        if (searchEvents != null) {
            searchEvents.select(eventId, visibleCourses, category);
        }
    }

    /** Parses a source into preview rows without persisting them. */
    public SyllabusPreview previewSyllabus(SyllabusSourceRequest request) {
        return syllabusImport.preview(request);
    }

    /** Persists only the edited rows confirmed by the user. */
    public SyllabusImportResult confirmSyllabusImport(ConfirmSyllabusImportInputData input) {
        return syllabusImport.confirm(input);
    }
}
