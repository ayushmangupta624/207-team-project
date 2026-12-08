package use_cases.grade_calc;

import entities.Assessment;

/**
 * The assessments of the selected course, ready to be shown as table rows.
 */
public class GradeTableOutputData {
    private final Assessment[] assessments;

    /**
     * Creates the output.
     *
     * @param assessments the course's assessments
     */
    public GradeTableOutputData(Assessment[] assessments) {
        this.assessments = assessments.clone();
    }

    public Assessment[] getAssessments() {
        return assessments.clone();
    }

    /**
     * Converts the assessments to table rows of {name, total, earned, weight}.
     *
     * @return one row per assessment
     */
    public Object[][] getAssessmentInfo() {
        final Object[][] info = new Object[this.assessments.length][];
        for (int i = 0; i < this.assessments.length; i++) {
            info[i] = this.assessments[i].getInfo();
        }
        return info;
    }
}
