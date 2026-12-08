package use_cases.courses_grade_breakdown.table.comparators;

import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

// Orders table rows by course grade percent value
public class PercentComparator extends RowComparator{

    public PercentComparator(boolean ascending) {
        super(ascending);
    }

    @Override
    public int compare(Row r1, Row r2) {
        return compareNumbers(r1.getCourseGradePercent(), r2.getCourseGradePercent());
    }

}
