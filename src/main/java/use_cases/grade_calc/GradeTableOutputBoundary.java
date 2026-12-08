package use_cases.grade_calc;

/**
 * Output boundary for loading a course's assessments into the grade table.
 */
public interface GradeTableOutputBoundary {

    /**
     * Called with the assessments of the selected course.
     *
     * @param data the assessments
     */
    void update(GradeTableOutputData data);

    /**
     * Called when the course is unknown or storage failed.
     *
     * @param error a message suitable for showing to the user
     */
    void prepareFailView(String error);
}
