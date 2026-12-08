package interface_adapters.courses_grade_breakdown;

import use_cases.courses_grade_breakdown.table.SortColumn;

import java.util.ArrayList;

// Stuff for one course panel formatted as text
public class CoursePanelState {

    private final String courseId;
    private String headerText = "";
    private boolean expanded = true;
    // Filters
    private boolean showPendingMark = true;
    private boolean showIncomplete = true;
    private boolean showUnweighted = false;

    private String sortColumn = SortColumn.DEFAULT_COLUMN;
    private boolean ascending = SortColumn.DEFAULT_ASCENDING;

    public CoursePanelState(String courseId) {
        this.courseId = courseId;
    }

    // String list for each row
    // % earned, weight, mark earned, total, name, due date
    private ArrayList<String[]> rows = new ArrayList<>();

    // Getters
    public String getCourseId() { return courseId; }
    public String getHeaderText() { return headerText; }
    public boolean isExpanded() { return expanded; }
    public boolean isShowPendingMark() { return showPendingMark; }
    public boolean isShowIncomplete() { return showIncomplete; }
    public boolean isShowUnweighted() { return showUnweighted; }
    public String getSortColumn() { return sortColumn; }
    public boolean isAscending() { return ascending; }
    public ArrayList<String[]> getRows() { return rows; }

    // Setters
    public void setHeaderText(String headerText) {
        this.headerText = headerText;
    }
    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }
    public void setFilters(boolean showPendingMark, boolean showIncomplete, boolean showUnweighted) {
        this.showPendingMark = showPendingMark;
        this.showIncomplete = showIncomplete;
        this.showUnweighted = showUnweighted;
    }
    public void setSort(String sortColumn, boolean ascending) {
        this.sortColumn = sortColumn;
        this.ascending = ascending;
    }
    public void setRows(ArrayList<String[]> rows) {
        this.rows = rows;
    }

}
