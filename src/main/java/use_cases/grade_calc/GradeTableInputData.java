package use_cases.grade_calc;

import entities.Course;

public class GradeTableInputData {
    private final Course course;

    public GradeTableInputData(Course course) {
        this.course = course;
    }

    public Course getCourse() {return this.course;}
}
