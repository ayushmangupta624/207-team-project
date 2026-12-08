package use_cases.courses_grade_breakdown.table;

public final class SortColumn {
    private SortColumn() {}

    public static final String PERCENT = "percent";
    public static final String WEIGHT = "weight";
    public static final String MARK = "mark";
    public static final String TOTAL = "total";
    public static final String NAME = "name";
    public static final String DUE_DATE = "dueDate";

    // Defaults
    public static final String DEFAULT_COLUMN = "percent";
    public static final boolean DEFAULT_ASCENDING = false;


}
