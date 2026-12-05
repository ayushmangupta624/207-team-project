package entities;

public class GradeTablePresenter implements GradeTableOutputBoundary{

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
}
