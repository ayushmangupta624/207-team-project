package use_cases.courses_grade_breakdown;

// Saved UI state of a course panel
// collapsed / expanded and filters applied
public class CoursePanelState {

    private final String courseId;
    private final boolean expanded;
    private final FilterOptions filters;

    public CoursePanelState(String courseId, boolean expanded,
                            FilterOptions filters) {
        this.courseId = courseId;
        this.expanded = expanded;
        this.filters = filters;
    }

    // Getters
    public String getCourseId() { return courseId; }
    public boolean isExpanded() { return expanded; }
    public FilterOptions getFilters() { return filters; }

    // Default filters
    public static CoursePanelState defaults(String courseId) {
        return new CoursePanelState(courseId, true, FilterOptions.defaults());
    }

}
