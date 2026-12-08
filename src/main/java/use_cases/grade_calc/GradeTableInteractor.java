package use_cases.grade_calc;

import entities.Assessment;
import entities.Course;
import use_cases.common.DataAccessException;

/**
 * Loads the graded assessments of a course so they can be shown (and edited) in the
 * grade calculator table.
 */
public class GradeTableInteractor implements GradeTableInputBoundary {
    private final GradeTableOutputBoundary presenter;
    private final GradeCalculatorDataAccessInterface dataAccess;

    /**
     * Creates the interactor.
     *
     * @param gradeTableOutputBoundary           where results are reported
     * @param gradeCalculatorDataAccessInterface where assessments come from
     */
    public GradeTableInteractor(GradeTableOutputBoundary gradeTableOutputBoundary,
                                GradeCalculatorDataAccessInterface gradeCalculatorDataAccessInterface) {
        this.dataAccess = gradeCalculatorDataAccessInterface;
        this.presenter = gradeTableOutputBoundary;
    }

    @Override
    public void execute(GradeTableInputData data) {
        final Course course = data.getCourse();
        if (course == null || !dataAccess.courseExists(course.getId())) {
            presenter.prepareFailView("Course not found.");
            return;
        }
        try {
            final Assessment[] assessments = dataAccess.get(course.getId());
            presenter.update(new GradeTableOutputData(assessments));
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Could not load grades: " + ex.getMessage());
        }
    }
}
