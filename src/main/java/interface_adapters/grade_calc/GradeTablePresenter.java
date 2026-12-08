package interface_adapters.grade_calc;

import use_cases.grade_calc.GradeTableOutputBoundary;
import use_cases.grade_calc.GradeTableOutputData;

public class GradeTablePresenter implements GradeTableOutputBoundary {

    private final GradeCalculatorViewModel gradeCalculatorViewModel;

    public GradeTablePresenter(GradeCalculatorViewModel gradeCalculatorViewModel) {
        this.gradeCalculatorViewModel = gradeCalculatorViewModel;
    }

    @Override
    public void update(GradeTableOutputData data) {
        GradeCalculatorState state = this.gradeCalculatorViewModel.getState();
        state.setData(data.getAssessmentInfo());
        this.gradeCalculatorViewModel.notifyTableChanged();
    }

    @Override
    public void prepareFailView(String error) {
        gradeCalculatorViewModel.notifyError(error);
    }
}
