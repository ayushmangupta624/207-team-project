package entities;

public class GradeCalculatorPresenter implements GradeCalculatorOutputBoundary {

    private final GradeCalculatorViewModel gradeCalculatorViewModel;

    public GradeCalculatorPresenter(GradeCalculatorViewModel gradeCalculatorViewModel) {
        this.gradeCalculatorViewModel = gradeCalculatorViewModel;
    }

    @Override
    public void prepareSuccessView(GradeCalculatorOutputData response) {
        GradeCalculatorState state = gradeCalculatorViewModel.getState();

        gradeCalculatorViewModel.notifyGradesChanged();
    }

    @Override
    public void prepareFailView(String error) {

    }
}
