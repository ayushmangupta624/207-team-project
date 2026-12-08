package use_cases.grade_calc;

import entities.Assessment;

public class GradeTableOutputData {
    Assessment[] assessments;

    public GradeTableOutputData(Assessment[] assessments) {
        this.assessments = assessments;
    }

    public Assessment[] getAssessments() {
        return assessments;
    }

    public Object[][] getAssessmentInfo() {
        Object[][] info = new Object[this.assessments.length][4];
        for (int i = 0; i < this.assessments.length; i++) {
            info[i] = this.assessments[i].getInfo();
        }
        return info;
    }
}
