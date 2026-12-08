package use_cases.courses_grade_breakdown;

import entities.Course;
import entities.Event;
import entities.RunningGradeCalc;
import use_cases.courses_grade_breakdown.CoursesGBOutputData.CourseSummary;
import use_cases.courses_grade_breakdown.table.CourseTableInputBoundary;
import use_cases.courses_grade_breakdown.table.CourseTableInputData;
import use_cases.courses_grade_breakdown.table.SortColumn;

import java.util.ArrayList;

public class CoursesGBInteractor implements CoursesGBInputBoundary{

    private final GradeDataAccessInterface gradeDataAccess;
    private final CourseTableInputBoundary courseTable;
    private final CoursesGBOutputBoundary presenter;

    public CoursesGBInteractor(GradeDataAccessInterface gradeDataAccess,
                               CourseTableInputBoundary courseTable,
                               CoursesGBOutputBoundary presenter) {
        this.gradeDataAccess = gradeDataAccess;
        this.courseTable = courseTable;
        this.presenter = presenter;
    }

    @Override
    public void execute() {

        ArrayList<CourseSummary> courseSummaries = buildSummaries();

        presenter.present(new CoursesGBOutputData(courseSummaries));

        for (CourseSummary summary : courseSummaries) {
            courseTable.execute(new CourseTableInputData(summary.getCourseID(),
                    FilterOptions.defaults(), SortColumn.DEFAULT_COLUMN,
                    SortColumn.DEFAULT_ASCENDING));
        }

    }

    private ArrayList<CourseSummary> buildSummaries() {
        ArrayList<CourseSummary> summaries = new ArrayList<>();

        for (Course course : gradeDataAccess.getAllCourses()) {
            ArrayList<Event> events = gradeDataAccess.getEventsByCourseID(course.getId());
            Double percent = RunningGradeCalc.calculate(events);
            summaries.add(new CourseSummary(course.getId(), course.getCode(),
                    course.getName(), percent));
        }
        return summaries;

    }



}
