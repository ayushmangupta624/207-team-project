package use_cases.sync_courses;

import java.util.List;

import entities.Course;

/**
 * A source of the student's course list, such as the Quercus (Canvas) API.
 *
 * <p>The use case depends on this abstraction, not on HTTP or JSON (Dependency Inversion).
 * The real implementation is an <b>Adapter</b> around the Canvas REST API; tests and
 * offline demos plug in a fake.</p>
 */
public interface CourseProviderInterface {

    /**
     * Fetches every course the student is enrolled in.
     *
     * @return the courses
     * @throws CourseProviderException if the source is unreachable or rejects the request
     */
    List<Course> fetchCourses() throws CourseProviderException;

    /**
     * A short description of where courses come from, for the UI ("Quercus", "offline sample").
     *
     * @return the description
     */
    String describeSource();
}
