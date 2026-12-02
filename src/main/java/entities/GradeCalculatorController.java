package entities;

public class GradeCalculatorController {
    private final GradeCalculatorInputBoundary gradeCalculatorInputBoundary;

    public GradeCalculatorController(GradeCalculatorInputBoundary gradeCalculatorUseCaseInteractor) {
        this.gradeCalculatorInputBoundary = gradeCalculatorUseCaseInteractor;
    }

    public void display(Course course) {
        final GradeCalculatorInputData gradeCalculatorInputData = new GradeCalculatorInputData(course);
        gradeCalculatorInputBoundary.calculate(gradeCalculatorInputData);
    }
}
