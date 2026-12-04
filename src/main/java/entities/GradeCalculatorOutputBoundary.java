package entities;

public interface GradeCalculatorOutputBoundary {
    void prepareSuccessView(GradeCalculatorOutputData response);

    void prepareFailView(String error);
}
