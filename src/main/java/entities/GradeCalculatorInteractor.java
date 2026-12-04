package entities;

// Use case interactor to calculate the average and projected grades for a course the user is taking.
public class GradeCalculatorInteractor implements GradeCalculatorInputBoundary{
    private GradeCalculatorOutputBoundary gradeCalculatorOutputBoundary;
    private GradeCalculatorDataAccessInterface dataAccessInterface;

    public GradeCalculatorInteractor(GradeCalculatorOutputBoundary gradeCalculatorOutputBoundary,
                                     GradeCalculatorDataAccessInterface gradeCalculatorDataAccessInterface) {
        this.dataAccessInterface = gradeCalculatorDataAccessInterface;
        this.gradeCalculatorOutputBoundary = gradeCalculatorOutputBoundary;
    }

    @Override
    public void execute(GradeCalculatorInputData data) {
        Course course = data.getCourse();
        if (dataAccessInterface.courseExists(course)) {
            Assessment[] assessments = dataAccessInterface.get(course);
        }
    }
}
