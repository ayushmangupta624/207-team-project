package use_cases.courses_grade_breakdown.table;

import entities.Event;
import entities.GradeInfo;
import use_cases.courses_grade_breakdown.FilterFlowchart;
import use_cases.courses_grade_breakdown.FilterOptions;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;
import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

import java.util.ArrayList;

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
        String sortByColumn = inputData.getSortByColumn();
        boolean ascending = inputData.isAscending();

        ArrayList<Row> rows = new ArrayList<>();
        for (Event e: gradeDataAccess.getEventsByCourseID(courseId)) {
            if (FilterFlowchart.isShown(e, filters)) {
                rows.add(buildRow(e));
            }
        }

    }

    private Row buildRow(Event e) {
        if (!e.isGraded()) {
            return new Row(e.getId(), e.getName(), e.getDate(),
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
        return new Row(e.getId(), e.getName(), e.getDate(),
                courseGradePercent, weight, earned, total);
    }





}
