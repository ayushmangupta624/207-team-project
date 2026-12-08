package use_cases.sync_courses;

import java.util.List;

import entities.Course;

/**
 * What the sync-courses use case needs from storage (Interface Segregation).
 */
public interface SyncCoursesDataAccessInterface {

    /**
     * Inserts new courses and updates the code/name of existing ones, keeping any colour the
     * user already chose. All or nothing.
     *
     * @param courses the courses to store
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void saveAllCourses(List<Course> courses);
}
