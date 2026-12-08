package use_cases.grade_calc;

/**
 * Input boundary for calculating running, predicted and required grades.
 */
public interface GradeCalculatorInputBoundary {

    /**
     * Calculates grades from the table rows.
     *
     * @param data the table rows and optional target
     */
    void calculate(GradeCalculatorInputData data);
}
