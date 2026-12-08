package use_cases.sync_courses;

/**
 * Input boundary for pulling the student's course list from Quercus into local storage.
 * There is no input data: the provider already knows whose courses to fetch.
 */
public interface SyncCoursesInputBoundary {

    /**
     * Fetches courses from the provider and stores them.
     */
    void execute();
}
