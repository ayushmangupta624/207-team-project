package interface_adapters.grade_calc;

import entities.Course;

import java.util.ArrayList;

public class GradeCalculatorState {
    private Course[] courses;
    private Object[][] data;

    public Course[] getCourses() {return courses;}

    public Object[][] getData() {
        return data;
    }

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

    public void setData(Object[][] data) {
        this.data = data;
    }
}
