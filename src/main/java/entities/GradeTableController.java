package entities;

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
