package interface_adapters.grade_calc;

import use_cases.grade_calc.GradeCalculatorOutputBoundary;
import use_cases.grade_calc.GradeCalculatorOutputData;

public class GradeCalculatorPresenter implements GradeCalculatorOutputBoundary {

    private final GradeCalculatorViewModel gradeCalculatorViewModel;

    public GradeCalculatorPresenter(GradeCalculatorViewModel gradeCalculatorViewModel) {
        this.gradeCalculatorViewModel = gradeCalculatorViewModel;
    }

    @Override
    public void prepareSuccessView(GradeCalculatorOutputData response) {
        gradeCalculatorViewModel.notifyGradesChanged(response);
    }

    @Override
    public void prepareFailView(String error) {
        gradeCalculatorViewModel.notifyError(error);
    }
}
