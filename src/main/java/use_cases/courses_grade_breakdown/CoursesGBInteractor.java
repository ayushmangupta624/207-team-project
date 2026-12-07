package use_cases.courses_grade_breakdown;

import entities.Course;
import entities.Event;
import entities.RunningGradeCalc;
import use_cases.courses_grade_breakdown.CoursesGBOutputData.CourseSummary;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class CoursesGBInteractor implements CoursesGBInputBoundary{

    private final GradeDataAccessInterface gradeDataAccess;
    private final CoursesGBOutputBoundary presenter;

    public CoursesGBInteractor(GradeDataAccessInterface gradeDataAccess,
                               CoursesGBOutputBoundary presenter) {
        this.gradeDataAccess = gradeDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {

        ArrayList<CourseSummary> courseSummaries = new ArrayList<>();

        for (Course course: gradeDataAccess.getAllCourses()) {
            ArrayList<Event> events = gradeDataAccess.getEventsByCourseID(course.getId());
            // Can be null, meaning no applicable events
            Double runningGrade = RunningGradeCalc.calculate(events);


            courseSummaries.add(new CourseSummary(course.getId(), course.getCode(), course.getName(),
                    runningGrade));

        }

        presenter.present(new CoursesGBOutputData(courseSummaries));
    }


}
