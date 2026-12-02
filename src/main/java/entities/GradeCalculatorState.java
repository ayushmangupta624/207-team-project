package entities;

import java.util.ArrayList;

public class GradeCalculatorState {
    private Course[] courses;

    public Course[] getCourses() {return courses;}
    public ArrayList<String> getCourseNames() {
        ArrayList<String> courseNames = new ArrayList<>();
        for (Course course: courses) {
            courseNames.add(course.getName());
        }
        return courseNames;
    }

    public void setCourses(Course[] courses) {
        this.courses = courses;
    }
}
