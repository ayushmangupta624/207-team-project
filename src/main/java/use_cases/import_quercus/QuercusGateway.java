package use_cases.import_quercus;

import entities.Course;
import entities.Event;

import java.io.IOException;
import java.util.List;

/** Where course data comes from (the Quercus API in the app, a fake in tests). */
public interface QuercusGateway {

    List<Course> fetchCourses() throws IOException, InterruptedException;

    /** Assignments with a due date in the given course, as course events. */
    List<Event> fetchAssignments(String courseId) throws IOException, InterruptedException;
}
