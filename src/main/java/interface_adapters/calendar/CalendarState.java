package interface_adapters.calendar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import use_cases.search.SearchSuggestion;

/**
 * Everything the calendar screens show, in view-friendly form.
 */
public class CalendarState {
    private final Map<String, CourseDisplay> courses = new LinkedHashMap<>();
    private List<EventDisplay> events = new ArrayList<>();
    private int totalEventCount;
    private String message = "";
    private String error;
    private List<SearchSuggestion> suggestions = new ArrayList<>();

    /**
     * Returns the known courses in display order (personal pseudo-course first).
     *
     * @return the courses
     */
    public List<CourseDisplay> getCourses() {
        return new ArrayList<>(courses.values());
    }

    /**
     * Looks up a course for colour and code.
     *
     * @param courseId the id
     * @return the course, or null if unknown
     */
    public CourseDisplay getCourse(String courseId) {
        return courses.get(courseId);
    }

    /**
     * Replaces the course list.
     *
     * @param newCourses the courses to keep
     */
    public void setCourses(List<CourseDisplay> newCourses) {
        courses.clear();
        for (CourseDisplay c : newCourses) {
            courses.put(c.id(), c);
        }
    }

    public List<EventDisplay> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public void setEvents(List<EventDisplay> events) {
        this.events = new ArrayList<>(events);
    }

    public int getTotalEventCount() {
        return totalEventCount;
    }

    public void setTotalEventCount(int totalEventCount) {
        this.totalEventCount = totalEventCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public List<SearchSuggestion> getSuggestions() {
        return Collections.unmodifiableList(suggestions);
    }

    public void setSuggestions(List<SearchSuggestion> suggestions) {
        this.suggestions = new ArrayList<>(suggestions);
    }
}
