package use_cases.grade_calc;

import java.util.ArrayList;
import java.util.List;

import entities.Assessment;
import entities.GradeInfo;

/**
 * Computes a running average, a predicted final grade and (optionally) the average still
 * needed to reach a target, from the rows of the editable assessment table.
 *
 * <p>Rows missing a weight or total are ignored; rows with a weight and total but no earned
 * mark count as remaining work. This lets the student type hypothetical marks into the table
 * and press Calculate to see "what if".</p>
 */
public class GradeCalculatorInteractor implements GradeCalculatorInputBoundary {
    private static final int NAME_COLUMN = 0;
    private static final int TOTAL_COLUMN = 1;
    private static final int EARNED_COLUMN = 2;
    private static final int WEIGHT_COLUMN = 3;
    private static final double PERCENT = 100.0;
    private static final double EPSILON = 1e-9;

    private final GradeCalculatorOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param gradeCalculatorOutputBoundary where results are reported
     */
    public GradeCalculatorInteractor(GradeCalculatorOutputBoundary gradeCalculatorOutputBoundary) {
        this.presenter = gradeCalculatorOutputBoundary;
    }

    @Override
    public void calculate(GradeCalculatorInputData data) {
        final Object[][] rows = data.getData();
        if (rows == null || rows.length == 0) {
            presenter.prepareFailView("No data entered");
            return;
        }
        final Double target = data.getTarget();
        if (target != null && (!Double.isFinite(target) || target < 0 || target > PERCENT)) {
            presenter.prepareFailView("Target grade must be between 0 and 100.");
            return;
        }
        final List<Assessment> assessments;
        try {
            assessments = toAssessments(rows);
        } catch (IllegalArgumentException ex) {
            presenter.prepareFailView(ex.getMessage());
            return;
        }
        final double totalWeight = assessments.stream().mapToDouble(Assessment::getWeight).sum();
        if (totalWeight > PERCENT + EPSILON) {
            presenter.prepareFailView(String.format("Weights add up to %.1f%%, which is more than 100%%.", totalWeight));
            return;
        }

        final double average = calculateAverage(assessments);
        final double weightCompleted = completedWeight(assessments);
        final double predicted = calculatePredicted(assessments);
        final Double required = requiredAverage(target, average, weightCompleted);
        presenter.prepareSuccessView(new GradeCalculatorOutputData(predicted, average, weightCompleted, required));
    }

    /**
     * Converts table rows into assessments, skipping rows without a weight or total.
     *
     * @param rows the raw table rows
     * @return the usable assessments
     * @throws IllegalArgumentException if a value is negative or otherwise invalid
     */
    static List<Assessment> toAssessments(Object[][] rows) {
        final List<Assessment> result = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            final Object[] row = rows[i];
            final Double total = toDouble(cell(row, TOTAL_COLUMN), "Total points", i);
            final Double earned = toDouble(cell(row, EARNED_COLUMN), "Points earned", i);
            final Double weight = toDouble(cell(row, WEIGHT_COLUMN), "Weight", i);
            if (total == null || weight == null) {
                continue;
            }
            final Object nameCell = cell(row, NAME_COLUMN);
            final String name = nameCell == null || nameCell.toString().isBlank()
                    ? "Row " + (i + 1) : nameCell.toString();
            result.add(new Assessment(name, total, earned, weight));
        }
        return result;
    }

    /**
     * Running weighted average over marked assessments, as a percentage.
     *
     * @param assessments the assessments
     * @return the average, or 0 if nothing is marked
     */
    public static double calculateAverage(List<Assessment> assessments) {
        double weightedEarned = 0;
        double markedWeight = 0;
        for (Assessment a : assessments) {
            if (a.isMarked() && a.getWeight() > 0) {
                weightedEarned += a.getPercent() / PERCENT * a.getWeight();
                markedWeight += a.getWeight();
            }
        }
        return markedWeight > 0 ? weightedEarned / markedWeight * PERCENT : 0;
    }

    /**
     * Predicted final grade: marked work at its weighted average, remaining work at the
     * unweighted mean of the marks so far.
     *
     * @param assessments the assessments
     * @return the predicted final percentage, or 0 if nothing is marked
     */
    public static double calculatePredicted(List<Assessment> assessments) {
        double percentSum = 0;
        int marked = 0;
        for (Assessment a : assessments) {
            if (a.isMarked() && a.getWeight() > 0) {
                percentSum += a.getPercent();
                marked++;
            }
        }
        if (marked == 0) {
            return 0;
        }
        final double meanPercent = percentSum / marked;
        final double completed = completedWeight(assessments);
        return calculateAverage(assessments) / PERCENT * completed
                + (PERCENT - completed) * meanPercent / PERCENT;
    }

    /**
     * Sum of the weights of marked assessments.
     *
     * @param assessments the assessments
     * @return the completed weight in percent
     */
    public static double completedWeight(List<Assessment> assessments) {
        return assessments.stream()
                .filter(a -> a.isMarked() && a.getWeight() > 0)
                .mapToDouble(GradeInfo::getWeight)
                .sum();
    }

    /**
     * Average needed on the remaining weight to finish at the target.
     *
     * @param target          the desired final grade, or null
     * @param average         running average
     * @param weightCompleted weight already marked
     * @return the required average, or null if no target or nothing remains
     */
    static Double requiredAverage(Double target, double average, double weightCompleted) {
        if (target == null) {
            return null;
        }
        final double remaining = PERCENT - weightCompleted;
        if (remaining <= EPSILON) {
            return null;
        }
        final double earnedSoFar = average / PERCENT * weightCompleted;
        return (target - earnedSoFar) / remaining * PERCENT;
    }

    private static Object cell(Object[] row, int index) {
        return row != null && index < row.length ? row[index] : null;
    }

    private static Double toDouble(Object value, String label, int rowIndex) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        final String text = value.toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " in row " + (rowIndex + 1) + " must be a number.");
        }
    }
}
