package use_cases.grade_calc;

public class GradeCalculatorInputData {
    private final Object[][] data;

    public GradeCalculatorInputData(Object[][] data) {
        this.data = data;
    }

    public Object[][] getData() {
        return data;
    }
}
