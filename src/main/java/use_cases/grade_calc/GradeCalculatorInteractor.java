package use_cases.grade_calc;

import entities.Assessment;

public class GradeCalculatorInteractor implements GradeCalculatorInputBoundary {
    private final GradeCalculatorOutputBoundary gradeCalculatorOutputBoundary;

    public GradeCalculatorInteractor(GradeCalculatorOutputBoundary gradeCalculatorOutputBoundary) {
        this.gradeCalculatorOutputBoundary = gradeCalculatorOutputBoundary;
    }

    @Override
    public void calculate(GradeCalculatorInputData data) {
        Object[][] rows = data.getData();
        Assessment[] assessments = new Assessment[rows.length];
        if (rows.length == 0) {
            gradeCalculatorOutputBoundary.prepareFailView("No data entered");
            return;
        }
        try {
            assessmentsLoop:
            for (int row = 0; row < rows.length; row++) {
                Assessment newAssessment = new Assessment(null, 0.1, 0.0, 0.0);
                for (int i = 0; i < rows[row].length; i++) {
                    // ignore the assessment if total, earned or weight is empty (null)
                    if (rows[row][i] == null && i != 0) {
                        assessments[row] = new Assessment(null, 0.1, 0.0, 0.0);
                        continue assessmentsLoop;
                    }
                    switch(i) {
                        case 0:
                            newAssessment.setName((String) rows[row][i]);
                            break;
                        case 1:
                            newAssessment.setTotal((double) rows[row][i]);
                            break;
                        case 2:
                            newAssessment.setEarned((double) rows[row][i]);
                            break;
                        case 3:
                            newAssessment.setWeight((double) rows[row][i]);
                            break;
                    }
                }
                assessments[row] = newAssessment;
            }
        } catch (IllegalArgumentException e) {
            gradeCalculatorOutputBoundary.prepareFailView(e.getMessage());
            return;
        }
        double predicted = calculatePredicted(assessments);
        double average = calculateAverage(assessments);
        GradeCalculatorOutputData outputData = new GradeCalculatorOutputData(predicted, average);
        gradeCalculatorOutputBoundary.prepareSuccessView(outputData);
    }

    /* Calculates predicted final mark based off of the running average
     * and the mean grade earned on previous assessments
     */
    public double calculatePredicted(Assessment[] assessments) {
        double totalPercent = 0;
        double totalWeight = 0;
        int numAssignments = 0;
        double average;
        for (Assessment assessment : assessments) {
            if (assessment.getTotal() > 0 && assessment.getEarned() >= 0 && assessment.getWeight() > 0) {
                totalPercent += assessment.getEarned() / assessment.getTotal() * 100;
                totalWeight += assessment.getWeight();
                numAssignments += 1;
            }
        }
        if (numAssignments == 0) {
            return 0;
        }
        if (assessments.length > 0) {
            average = totalPercent / numAssignments;
            return calculateAverage(assessments) / 100 * totalWeight + (100 - totalWeight) * average / 100;
        } else {
            return 0;
        }
    }

    // Calculates running average of assessments
    public double calculateAverage(Assessment[] assessments) {
        double totalEarned = 0;
        double totalWeight = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getTotal() > 0 && assessment.getEarned() >= 0) {
                totalEarned += assessment.getEarned() / assessment.getTotal() * assessment.getWeight();
                totalWeight += assessment.getWeight();
            }
        }
        if (totalWeight > 0) {
            return totalEarned / totalWeight * 100;
        } else {
            return 0;
        }
    }
}
