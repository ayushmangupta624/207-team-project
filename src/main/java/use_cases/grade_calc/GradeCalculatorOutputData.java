package use_cases.grade_calc;

/**
 * Result of a grade calculation.
 */
public class GradeCalculatorOutputData {
    private final double predicted;
    private final double average;
    private final double weightCompleted;
    private final Double requiredAverage;

    /**
     * Creates the result.
     *
     * @param predicted       predicted final grade if remaining work matches the current average
     * @param average         running weighted average of marked work (0-100)
     * @param weightCompleted total weight (percent of course) that has been marked
     * @param requiredAverage average needed on remaining work to hit the target, or {@code null}
     *                        if no target was given or no weight remains
     */
    public GradeCalculatorOutputData(double predicted, double average,
                                     double weightCompleted, Double requiredAverage) {
        this.predicted = predicted;
        this.average = average;
        this.weightCompleted = weightCompleted;
        this.requiredAverage = requiredAverage;
    }

    public double getAverage() {
        return average;
    }

    public double getPredicted() {
        return predicted;
    }

    public double getWeightCompleted() {
        return weightCompleted;
    }

    public Double getRequiredAverage() {
        return requiredAverage;
    }
}
