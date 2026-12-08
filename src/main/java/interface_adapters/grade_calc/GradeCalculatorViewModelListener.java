package interface_adapters.grade_calc;

import use_cases.grade_calc.GradeCalculatorOutputData;

public interface GradeCalculatorViewModelListener {
    /*
     * Grade calculator state was changed.
     */
    void tableChanged();

    /*
     * Calculated grades changed or threw an error.
     */
    void gradesChanged(double predicted, double average);

    /** Reports the complete result; older listeners still receive their original two values. */
    default void gradesChanged(GradeCalculatorOutputData result) {
        gradesChanged(result.getPredicted(), result.getAverage());
    }

    /*
     * Error risen during calculation.
     */
    void errorRisen(String error);
}
