package use_cases.grade_calc;

/**
 * Output boundary for the grade calculator.
 */
public interface GradeCalculatorOutputBoundary {

    /**
     * Called with the computed grades.
     *
     * @param response the results
     */
    void prepareSuccessView(GradeCalculatorOutputData response);

    /**
     * Called when the table contained invalid values.
     *
     * @param error a message suitable for showing to the user
     */
    void prepareFailView(String error);
}
