package use_cases.sync_courses;

/**
 * Output boundary for the sync-courses use case.
 */
public interface SyncCoursesOutputBoundary {

    /**
     * Called when courses were fetched and stored.
     *
     * @param outputData what was stored
     */
    void prepareSuccessView(SyncCoursesOutputData outputData);

    /**
     * Called when the provider or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
