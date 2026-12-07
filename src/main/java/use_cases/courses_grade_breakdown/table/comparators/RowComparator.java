package use_cases.courses_grade_breakdown.table.comparators;

import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

import java.time.LocalDate;
import java.util.Comparator;

public abstract class RowComparator implements Comparator<Row> {

    private final boolean ascending;

    public RowComparator(boolean ascending) {
        this.ascending = ascending;
    }

    int compareNumbers(Double a, Double b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;   // null should be greater
        }
        if (b == null) {
            return -1;
        }
        return applyDirection(a.compareTo(b));
    }


    int compareText(String a, String b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;   // null should be greater when ascending
        }
        if (b == null) {
            return -1;
        }
        return applyDirection(a.compareTo(b));
    }


    int compareDates(LocalDate a, LocalDate b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        return applyDirection(a.compareTo(b));
    }

    private int applyDirection(int result) {
        if (ascending) {
            return result;
        }
        return -result;
    }

}
