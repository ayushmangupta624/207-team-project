package use_cases.courses_grade_breakdown.table.comparators;

import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

public class DueDateComparator extends RowComparator {

    public DueDateComparator(boolean ascending) {
        super(ascending);
    }

    @Override
    public int compare(Row r1, Row r2) {
        return compareDates(r1.getDueDate(), r2.getDueDate());
    }
}
