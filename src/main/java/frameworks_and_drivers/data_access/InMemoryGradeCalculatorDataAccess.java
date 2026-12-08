package frameworks_and_drivers.data_access;

import entities.Assessment;
import entities.Course;
import use_cases.grade_calc.GradeCalculatorDataAccessInterface;

import java.util.HashMap;

// Fake data acccess object for testing grade calculator
public class InMemoryGradeCalculatorDataAccess implements GradeCalculatorDataAccessInterface {
    private Course[] courses;
    private HashMap<String, Assessment[]> data = new HashMap<String, Assessment[]>();

    public InMemoryGradeCalculatorDataAccess() {
        this.courses = new Course[]{new Course("1", "CSC207", "software design", "#FFFFFF"),
                new Course("2", "MAT235", "multivariable calculus", "#FFFFFF")};
        Assessment a = new Assessment("tt1", 10.0, 4.0, 40.0);
        Assessment b = new Assessment("rah", 100.0, 50.0, 30.0);
        Assessment c = new Assessment("ba", 100.0, 70.0, 30.0);
        data.put(courses[0].getId(), new Assessment[]{a, b});
        data.put(courses[1].getId(), new Assessment[]{c});
    }

    @Override
    public boolean courseExists(String course) {
        return data.containsKey(course);
    }

    @Override
    public Assessment[] get(String course) {
        return data.get(course);
    }
}
