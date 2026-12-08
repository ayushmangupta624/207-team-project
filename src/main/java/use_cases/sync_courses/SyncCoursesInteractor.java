package use_cases.sync_courses;

import java.util.List;

import entities.Course;
import use_cases.common.DataAccessException;

/**
 * Fetches the student's courses from a {@link CourseProviderInterface} (Quercus in
 * production) and stores them locally so they can be used offline.
 */
public class SyncCoursesInteractor implements SyncCoursesInputBoundary {
    private final CourseProviderInterface provider;
    private final SyncCoursesDataAccessInterface dataAccess;
    private final SyncCoursesOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param provider   where courses come from
     * @param dataAccess where they are stored
     * @param presenter  where results are reported
     */
    public SyncCoursesInteractor(CourseProviderInterface provider,
                                 SyncCoursesDataAccessInterface dataAccess,
                                 SyncCoursesOutputBoundary presenter) {
        this.provider = provider;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        try {
            final List<Course> courses = provider.fetchCourses();
            if (courses.isEmpty()) {
                presenter.prepareFailView("No courses were returned by " + provider.describeSource() + ".");
                return;
            }
            dataAccess.saveAllCourses(courses);
            presenter.prepareSuccessView(new SyncCoursesOutputData(
                    courses.stream().map(Course::getCode).toList(), provider.describeSource()));
        } catch (CourseProviderException | DataAccessException ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}
