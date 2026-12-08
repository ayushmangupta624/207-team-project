package use_cases.grade_calc;

import entities.Course;

/**
 * Input for the grade table: which course to show.
 */
public class GradeTableInputData {
    private final Course course;

    /**
     * Creates the input.
     *
     * @param course the selected course
     */
    public GradeTableInputData(Course course) {
        this.course = course;
    }

    public Course getCourse() {
        return this.course;
    }
}
