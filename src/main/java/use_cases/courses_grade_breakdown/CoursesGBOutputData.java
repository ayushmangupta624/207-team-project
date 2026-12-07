package use_cases.courses_grade_breakdown;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class CoursesGBOutputData {

    private final ArrayList<CourseSummary> courses;

    public CoursesGBOutputData(ArrayList<CourseSummary> courses) {
        this.courses = courses;
    }

    public ArrayList<CourseSummary> getCourses() { return this.courses; }

    public static class CourseSummary {
        private final String courseID;
        private final String code;
        private final String name;
        private final Double currentGrade;  // null means nothing marked yet

        public CourseSummary(String courseID, String code, String name, Double currentGrade) {
            this.courseID = courseID;
            this.code = code;
            this.name = name;
            this.currentGrade = currentGrade;
        }

        // Getters
        public String getCourseID() { return this.courseID; }
        public String getCode() { return this.code; }
        public String getName() { return this.name; }
        public Double getCurrentGrade() { return this.currentGrade; }

    }


}
