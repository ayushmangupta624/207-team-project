package use_cases.courses_grade_breakdown.table;

import use_cases.courses_grade_breakdown.FilterOptions;

import java.time.LocalDate;
import java.util.ArrayList;

public class CourseTableOutputData {

    private final String courseId;
    private final FilterOptions filters;
    private final String sortColumn;
    private final boolean ascending;
    private final ArrayList<Row> rows;

    public CourseTableOutputData(String courseId, FilterOptions filters,
                                 String sortColumn, boolean ascending, ArrayList<Row> rows) {
        this.courseId = courseId;
        this.filters = filters;
        this.sortColumn = sortColumn;
        this.ascending = ascending;
        this.rows = rows;
    }

    // Getters
    public String getCourseId() { return courseId; }
    public FilterOptions getFilters() { return filters; }
    public String getSortColumn() { return sortColumn; }
    public boolean isAscending() { return ascending; }
    public ArrayList<Row> getRows() { return rows; }

    /**
     * A row in the table
     * percent earned, weight, mark, total are null when they don't apply
     *      (ungraded events have no grade info; unmarked events have no mark or percent)
     *
     */
    public static class Row {
        private final String eventId;
        private final String name;
        private final LocalDate dueDate;
        private final Double courseGradePercent;    // course grade percentage earned from event
        private final Double weight;     // course weight / grade percentage of event (e.g. worth 25%)
        private final Double earned;    // mark / score earned for event (e.g. the 8 in 8/10)
        private final Double total;     // total / max possible mark / score for event (e.g. the 10 in 8/10)

        public Row(String eventId, String name, LocalDate dueDate,
                   Double courseGradePercent, Double weight,
                   Double earned, Double total) {
            this.eventId = eventId;
            this.name = name;
            this.dueDate = dueDate;
            this.courseGradePercent = courseGradePercent;
            this.weight = weight;
            this.earned = earned;
            this.total = total;
        }

        // Getters
        public String getEventId() { return eventId; }
        public String getName() { return name; }
        public LocalDate getDueDate() { return dueDate; }
        public Double getCourseGradePercent() { return courseGradePercent; }
        public Double getWeight() { return weight; }
        public Double getEarned() { return earned; }
        public Double getTotal() { return total; }
    }


}
