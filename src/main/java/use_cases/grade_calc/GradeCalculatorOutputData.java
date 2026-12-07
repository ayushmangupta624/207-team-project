package use_cases.grade_calc;

public class GradeCalculatorOutputData {
    private double predicted;
    private double average;

    public GradeCalculatorOutputData(double predicted, double average) {
        this.predicted = predicted;
        this.average = average;
    }

    public double getAverage() {
        return average;
    }
    public double getPredicted() {
        return predicted;
    }
}
