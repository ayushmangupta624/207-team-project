package entities;

import java.util.ArrayList;

// Use case interactor to retrieve and display assessments for a given course
public class GradeCalculatorTableInteractor implements GradeCalculatorInputBoundary{
    private final GradeTableOutputBoundary gradeTableOutputBoundary;
    private final GradeCalculatorDataAccessInterface dataAccessInterface;

    public GradeCalculatorTableInteractor(GradeTableOutputBoundary gradeTableOutputBoundary,
                                     GradeCalculatorDataAccessInterface gradeCalculatorDataAccessInterface) {
        this.dataAccessInterface = gradeCalculatorDataAccessInterface;
        this.gradeTableOutputBoundary = gradeTableOutputBoundary;
    }

    @Override
    public void execute(GradeCalculatorInputData data) {
        Course course = data.getCourse();
        Assessment[] assessments = new Assessment[]{};
        if (dataAccessInterface.courseExists(course.getId())) {
            assessments = dataAccessInterface.get(course.getId());
        } else {
            System.out.println("no such course");
        }
        GradeTableOutputData outputData = new GradeTableOutputData(assessments);
        gradeTableOutputBoundary.update(outputData);
    }
}
