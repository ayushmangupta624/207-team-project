package entities;

public class GradeTableInputData {
    private final Course course;

    public GradeTableInputData(Course course) {
        this.course = course;
    }

    public Course getCourse() {return this.course;}
}
