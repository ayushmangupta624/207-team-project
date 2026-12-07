package entities;

public interface GradeCalculatorViewModelListener {
    /*
     * Grade calculator state was changed.
     */
    void tableChanged();

    /*
     * Calculated grades changed or threw an error.
     */
    void gradesChanged(double predicted, double average);
}
