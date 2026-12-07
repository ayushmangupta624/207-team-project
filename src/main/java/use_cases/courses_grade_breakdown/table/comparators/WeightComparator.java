package use_cases.courses_grade_breakdown.table.comparators;

import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

public class WeightComparator extends RowComparator {

    public WeightComparator(boolean ascending) {
        super(ascending);
    }

    @Override
    public int compare(Row r1, Row r2) {
        return compareNumbers(r1.getWeight(), r2.getWeight());
    }

}
