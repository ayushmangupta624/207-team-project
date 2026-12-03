package entities;

// Data access interface for the grade calculator use case
public interface GradeCalculatorDataAccessInterface {

    // Returns whether a course exists in the database.
    boolean courseExists(Course course);

    // Returns an array of the assessments for a given course
    Assessment[] get(Course course);
}
