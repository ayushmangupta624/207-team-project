package use_cases.grade_calc;

import entities.*;

// Use case interactor to retrieve and display assessments for a given course
public class GradeTableInteractor implements GradeTableInputBoundary {
    private final GradeTableOutputBoundary gradeTableOutputBoundary;
    private final GradeCalculatorDataAccessInterface dataAccessInterface;

    public GradeTableInteractor(GradeTableOutputBoundary gradeTableOutputBoundary,
                                GradeCalculatorDataAccessInterface gradeCalculatorDataAccessInterface) {
        this.dataAccessInterface = gradeCalculatorDataAccessInterface;
        this.gradeTableOutputBoundary = gradeTableOutputBoundary;
    }

    @Override
    public void execute(GradeTableInputData data) {
        Course course = data.getCourse();
        Assessment[] assessments = new Assessment[]{};
        if (dataAccessInterface.courseExists(course.getId())) {
            assessments = dataAccessInterface.get(course.getId());
        } else {
            gradeTableOutputBoundary.prepareFailView("Course not found.");
            return;
        }
        GradeTableOutputData outputData = new GradeTableOutputData(assessments);
        gradeTableOutputBoundary.update(outputData);
    }
}
