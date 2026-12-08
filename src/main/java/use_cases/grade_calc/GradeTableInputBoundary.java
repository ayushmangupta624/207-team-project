package use_cases.grade_calc;

/**
 * Input boundary for showing a course's assessments in the grade table.
 */
public interface GradeTableInputBoundary {

    /**
     * Loads the assessments of the given course.
     *
     * @param data the selected course
     */
    void execute(GradeTableInputData data);
}
