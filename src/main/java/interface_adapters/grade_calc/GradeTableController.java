package interface_adapters.grade_calc;

import entities.Course;
import use_cases.grade_calc.GradeTableInputBoundary;
import use_cases.grade_calc.GradeTableInputData;

public class GradeTableController {
    private final GradeTableInputBoundary gradeCalculatorInputBoundary;

    public GradeTableController(GradeTableInputBoundary gradeCalculatorUseCaseInteractor) {
        this.gradeCalculatorInputBoundary = gradeCalculatorUseCaseInteractor;
    }

    public void display(Course course) {
        final GradeTableInputData gradeTableInputData = new GradeTableInputData(course);
        gradeCalculatorInputBoundary.execute(gradeTableInputData);
    }
}
