package use_cases.courses_grade_breakdown;

import entities.Course;
import entities.Event;
import entities.RunningGradeCalc;
import use_cases.courses_grade_breakdown.CoursesGBOutputData.CourseSummary;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Map;

public class CoursesGBInteractor implements CoursesGBInputBoundary{

    private final GradeDataAccessInterface gradeDataAccess;
    private final ViewStateDataAccessInterface viewStateDataAccess;
    private final CoursesGBOutputBoundary presenter;

    public CoursesGBInteractor(GradeDataAccessInterface gradeDataAccess,
                               ViewStateDataAccessInterface viewStateDataAccess,
                               CoursesGBOutputBoundary presenter) {
        this.gradeDataAccess = gradeDataAccess;
        this.viewStateDataAccess = viewStateDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {

        Map<String, CoursePanelState> saved = viewStateDataAccess.loadAll();
        ArrayList<CourseSummary> courseSummaries = new ArrayList<>();

        for (Course course: gradeDataAccess.getAllCourses()) {
            ArrayList<Event> events = gradeDataAccess.getEventsByCourseID(course.getId());
            // Can be null, meaning no applicable events
            Double runningGrade = RunningGradeCalc.calculate(events);

            // Getting the state of the course panel
            CoursePanelState state = saved.get(course.getId());
            if (state == null) {
                state = CoursePanelState.defaults(course.getId());
            }

            courseSummaries.add(new CourseSummary(course.getId(), course.getCode(), course.getName(),
                    runningGrade, state.isExpanded()));

        }

        presenter.present(new CoursesGBOutputData(courseSummaries));
    }

    @Override
    public void setExpanded(String courseId, boolean expanded) {
        viewStateDataAccess.saveExpanded(courseId, expanded);
    }


}
