package use_cases.grade_calc;

public interface GradeCalculatorOutputBoundary {
    void prepareSuccessView(GradeCalculatorOutputData response);

    void prepareFailView(String error);
}
