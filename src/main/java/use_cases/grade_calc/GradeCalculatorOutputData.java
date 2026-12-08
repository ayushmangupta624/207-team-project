package use_cases.grade_calc;

public class GradeCalculatorOutputData {
    private final double predicted;
    private final double average;
    private final Double required; // average needed on remaining work to reach the target, or null

    public GradeCalculatorOutputData(double predicted, double average) {
        this(predicted, average, null);
    }

    public GradeCalculatorOutputData(double predicted, double average, Double required) {
        this.predicted = predicted;
        this.average = average;
        this.required = required;
    }

    public double getAverage() {
        return average;
    }

    public double getPredicted() {
        return predicted;
    }

    public Double getRequired() {
        return required;
    }
}
