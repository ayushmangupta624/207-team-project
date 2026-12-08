package use_cases.courses_grade_breakdown;

public class FilterOptions {

    private final boolean showPendingMark;
    private final boolean showIncomplete;
    private final boolean showUngraded;

    public FilterOptions(boolean showPendingMark, boolean showIncomplete,
                         boolean showUngraded) {
        this.showPendingMark = showPendingMark;
        this.showIncomplete = showIncomplete;
        this.showUngraded = showUngraded;
    }

    // Starting filters: "mark pending" and "incomplete" on, "ungraded" off
    public static FilterOptions defaults() {
        return new FilterOptions(true, true, false);
    }

    public boolean isShowPendingMark() { return showPendingMark; }
    public boolean isShowIncomplete() { return showIncomplete; }
    public boolean isShowUngraded() { return showUngraded; }

}
