package use_cases.grade_calc;

import entities.Assessment;

/**
 * What the grade table use case needs from storage: the graded work of one course.
 * The SQLite implementation derives assessments from the course's graded calendar events,
 * so the calculator always reflects what is on the calendar.
 */
public interface GradeCalculatorDataAccessInterface {

    /**
     * Whether a course with the given id exists.
     *
     * @param courseId the course id
     * @return true if it exists
     */
    boolean courseExists(String courseId);

    /**
     * Returns the graded assessments of a course.
     *
     * @param courseId the course id
     * @return the assessments, possibly empty
     * @throws use_cases.common.DataAccessException if storage fails
     */
    Assessment[] get(String courseId);
}
