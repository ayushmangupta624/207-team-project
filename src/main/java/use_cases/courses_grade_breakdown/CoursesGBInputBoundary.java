package use_cases.courses_grade_breakdown;

public interface CoursesGBInputBoundary {

    // Show the Courses Grade Breakdown view
    // includes course panels, running grade, and breakdown table
    void execute();

    // Remembering if user opens or closes a panel
    void setExpanded(String courseId, boolean expanded);

}
