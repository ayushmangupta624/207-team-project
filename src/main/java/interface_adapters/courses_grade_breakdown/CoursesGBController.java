package interface_adapters.courses_grade_breakdown;

import use_cases.courses_grade_breakdown.CoursesGBInputBoundary;
import use_cases.courses_grade_breakdown.FilterOptions;
import use_cases.courses_grade_breakdown.table.CourseTableInputBoundary;
import use_cases.courses_grade_breakdown.table.CourseTableInputData;

public class CoursesGBController {

    private final CoursesGBInputBoundary coursesGB;
    private final CourseTableInputBoundary courseTable;

    public CoursesGBController(CoursesGBInputBoundary coursesGB,
                            CourseTableInputBoundary courseTable) {
        this.coursesGB = coursesGB;
        this.courseTable = courseTable;
    }

    // View opened, loads headers and tables
    public void loadCourses() {
        coursesGB.execute();
    }


    // Filter toggled, or column header clicked
    public void onTableOptionsChanged(String courseId, boolean showPendingMark,
                                boolean showIncomplete, boolean showUnweighted,
                                String sortColumn, boolean ascending) {
        FilterOptions filters = new FilterOptions(showPendingMark, showIncomplete,
                showUnweighted);
        courseTable.execute(new CourseTableInputData(courseId, filters,
                sortColumn, ascending));
    }

}
