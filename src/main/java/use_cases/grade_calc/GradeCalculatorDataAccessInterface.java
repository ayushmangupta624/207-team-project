package use_cases.grade_calc;

import entities.Assessment;

// Data access interface for the grade calculator use case
public interface GradeCalculatorDataAccessInterface {

    // Returns whether a course exists in the database.
    boolean courseExists(String courseId);

    // Returns an array of the assessments for a given course
    Assessment[] get(String courseId);
}
