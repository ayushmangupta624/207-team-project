package use_cases.courses_grade_breakdown;

import java.util.Map;

// Logs panel states
public interface ViewStateDataAccessInterface {

    // Map of course ID to the course's panel state in the UI
    Map<String, CoursePanelState> loadAll();

    // update if a course panel is expanded
    void saveExpanded(String courseId, boolean expanded);

    // Update the filters applied to a course
    void saveFilters(String courseId, FilterOptions filters);
}
