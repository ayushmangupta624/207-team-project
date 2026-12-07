package entities;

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
            gradeCalculatorOutputBoundary.prepareFailView("no data entered");
            return;
        }
        for (int row = 0; row < rows.length; row++) {
            Assessment newAssessment = new Assessment(null, 0.1, 0.0, 0.0);
            for (int i = 0; i < rows[row].length; i++) {
                if (rows[row][i] == null) {
                    gradeCalculatorOutputBoundary.prepareFailView("missing information");
                    return;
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
        double average;
        for (Assessment assessment : assessments) {
            if (assessment.getTotal() > 0 && assessment.getEarned() >= 0) {
                totalPercent += assessment.getEarned() / assessment.getTotal();
                totalWeight += assessment.getWeight();
                System.out.println(totalWeight);
            }
        }
        System.out.println(totalWeight);
        System.out.println(totalPercent);
        if (assessments.length > 0) {
            average = totalPercent / assessments.length;
            System.out.println(average);
            return calculateAverage(assessments) * totalWeight + (1 - totalWeight) * average;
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
            System.out.println(totalEarned / totalWeight);
            return totalEarned / totalWeight;
        } else {
            return 0;
        }
    }
}
