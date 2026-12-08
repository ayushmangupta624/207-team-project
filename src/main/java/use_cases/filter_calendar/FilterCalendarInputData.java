package use_cases.filter_calendar;

public class FilterCalendarInputData {

    private final String courseId;       // only this course's events (or personal ones); null for all
    private final boolean hideCompleted; // leave out completed events
    private final String text;           // only events whose name contains this; blank for all

    public FilterCalendarInputData(String courseId, boolean hideCompleted, String text) {
        this.courseId = courseId;
        this.hideCompleted = hideCompleted;
        this.text = text;
    }

    public String getCourseId() {
        return courseId;
    }

    public boolean isHideCompleted() {
        return hideCompleted;
    }

    public String getText() {
        return text;
    }
}
