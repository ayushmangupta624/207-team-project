package use_cases.courses_grade_breakdown.table.comparators;

import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

public class TotalComparator extends RowComparator {

    public TotalComparator(boolean ascending) {
        super(ascending);
    }

    @Override
    public int compare(Row r1, Row r2) {
        return compareNumbers(r1.getTotal(), r2.getTotal());
    }
}
