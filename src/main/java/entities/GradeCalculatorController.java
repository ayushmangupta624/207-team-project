package entities;

public class GradeCalculatorController {
    private final GradeCalculatorInputBoundary gradeCalculatorInputBoundary;

    public GradeCalculatorController(GradeCalculatorInputBoundary gradeCalculatorUseCaseInteractor) {
        this.gradeCalculatorInputBoundary = gradeCalculatorUseCaseInteractor;
    }

    public void execute(GradeCalculatorInputData data) {
        this.gradeCalculatorInputBoundary.calculate(data);
    }
}
