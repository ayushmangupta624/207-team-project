package use_cases.courses_grade_breakdown.table;

import entities.Event;
import entities.GradeInfo;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;
import use_cases.courses_grade_breakdown.FilterOptions;
import use_cases.courses_grade_breakdown.FilterFlowchart;
import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;
import use_cases.courses_grade_breakdown.table.comparators.PercentComparator;
import use_cases.courses_grade_breakdown.table.comparators.WeightComparator;
import use_cases.courses_grade_breakdown.table.comparators.MarkComparator;
import use_cases.courses_grade_breakdown.table.comparators.TotalComparator;
import use_cases.courses_grade_breakdown.table.comparators.NameComparator;
import use_cases.courses_grade_breakdown.table.comparators.DueDateComparator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

// Builds a course's table
public class CourseTableInteractor implements CourseTableInputBoundary {

    private final GradeDataAccessInterface gradeDataAccess;
    private final CourseTableOutputBoundary presenter;

    public CourseTableInteractor(GradeDataAccessInterface gradeDataAccess,
                                 CourseTableOutputBoundary presenter) {
        this.gradeDataAccess = gradeDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CourseTableInputData inputData) {

        String courseId = inputData.getCourseId();
        FilterOptions filters = inputData.getFilters();
        // picks the comparator / rules that rows are sorted by
        Comparator<Row> sorter = findSorter(inputData.getSortByColumn(), inputData.isAscending());

        ArrayList<Row> rows = new ArrayList<>();
        for (Event e: gradeDataAccess.getEventsByCourseID(courseId)) {
            if (FilterFlowchart.isShown(e, filters)) {
                rows.add(buildRow(e));
            }
        }
        // Uses the provided comparator to sort the list of rows in table
        rows.sort(sorter);

        // Bundles info and gives it to presenter
        presenter.present(new CourseTableOutputData(courseId, filters, inputData.getSortByColumn(),
                inputData.isAscending(), rows));


    }


    // Making a row
    private Row buildRow(Event e) {
        if (!e.isGraded()) {    // no grade info associated
            return new Row(e.getId(), e.getName(), e.getLocalDate(),
                    null, null, null, null);
        }

        // is valid because would not be null, or else already be returned in 'if (!e.isGraded())'
        GradeInfo gradeInfo = e.getGrade().get();
        Double courseGradePercent = null;   // course grade percentage earned from event
        double weight = gradeInfo.getWeight();     // course weight / grade percentage of event (e.g. worth 25%)
        Double earned = null;   // mark / score earned for event (e.g. the 8 in 8/10)
        double total = gradeInfo.getTotal();    // total / max possible mark / score for event (e.g. the 10 in 8/10)

        if (gradeInfo.isMarked()) {     // if true, then it has an earned grade
            earned = gradeInfo.getEarned();
            courseGradePercent = (earned / total) * weight;
        }
        return new Row(e.getId(), e.getName(), e.getLocalDate(),
                courseGradePercent, weight, earned, total);
    }

    /**
     * Picks the comparator class for the selected column to sort by
     */
    private Comparator<Row> findSorter(String column, boolean ascending) {
        Map<String, Comparator<Row>> sorts = new HashMap<>();
        sorts.put(SortColumn.PERCENT, new PercentComparator(ascending));
        sorts.put(SortColumn.WEIGHT, new WeightComparator(ascending));
        sorts.put(SortColumn.MARK, new MarkComparator(ascending));
        sorts.put(SortColumn.TOTAL, new TotalComparator(ascending));
        sorts.put(SortColumn.NAME, new NameComparator(ascending));
        sorts.put(SortColumn.DUE_DATE, new DueDateComparator(ascending));
        return sorts.get(column);
    }

}
