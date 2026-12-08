package use_cases.courses_grade_breakdown;

import entities.Course;
import entities.Event;

import java.util.ArrayList;

public interface GradeDataAccessInterface {

    // Return all courses
    ArrayList<Course> getAllCourses();

    // Return every event belonging to the given course
    ArrayList<Event> getEventsByCourseID(String courseId);

}
