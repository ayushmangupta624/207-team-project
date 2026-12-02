package entities;

public class GradeCalculatorInputData {
    private final Course course;

    public GradeCalculatorInputData(Course course) {
        this.course = course;
    }

    public Course getCourse() {return this.course;}
}
