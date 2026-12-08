package interface_adapters.grade_calc;

import use_cases.grade_calc.GradeCalculatorInputBoundary;
import use_cases.grade_calc.GradeCalculatorInputData;

public class GradeCalculatorController {
    private final GradeCalculatorInputBoundary gradeCalculatorInputBoundary;

    public GradeCalculatorController(GradeCalculatorInputBoundary gradeCalculatorUseCaseInteractor) {
        this.gradeCalculatorInputBoundary = gradeCalculatorUseCaseInteractor;
    }

    public void execute(Object[][] data) {
        GradeCalculatorInputData inputData = new GradeCalculatorInputData(data);
        this.gradeCalculatorInputBoundary.calculate(inputData);
    }
}
