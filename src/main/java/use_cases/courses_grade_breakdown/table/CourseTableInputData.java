package use_cases.courses_grade_breakdown.table;

import use_cases.courses_grade_breakdown.FilterOptions;

public class CourseTableInputData {

    private final String courseId;
    private final FilterOptions filters;
    private final String sortByColumn;
    private final boolean ascending;

    public CourseTableInputData(String courseId, FilterOptions filters,
                                String sortByColumn, boolean ascending) {
        this.courseId = courseId;
        this.filters = filters;
        this.sortByColumn = sortByColumn;
        this.ascending = ascending;
    }

    public String getCourseId() { return courseId; }
    public FilterOptions getFilters() { return filters; }
    public String getSortByColumn() { return sortByColumn; }
    public boolean isAscending() { return ascending; }

}
