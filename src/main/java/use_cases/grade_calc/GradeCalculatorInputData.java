package use_cases.grade_calc;

public class GradeCalculatorInputData {
    private final Object[][] data;
    private final Double target; // desired final grade in %, or null if none was entered

    public GradeCalculatorInputData(Object[][] data) {
        this(data, null);
    }

    public GradeCalculatorInputData(Object[][] data, Double target) {
        this.data = data;
        this.target = target;
    }

    public Object[][] getData() {
        return data;
    }

    public Double getTarget() {
        return target;
    }
}
