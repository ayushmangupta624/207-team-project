package use_cases.grade_calc;

public interface GradeTableOutputBoundary {
    /*
     * Updates assessment table in a grade calculator view
     */
    void update(GradeTableOutputData data);

    /*
     * Prepares fail view
     */
    void prepareFailView(String error);
}
