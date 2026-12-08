package use_cases.grade_calc;

/**
 * Input for the grade calculator: the rows of the editable assessment table plus an optional
 * target final grade.
 */
public class GradeCalculatorInputData {
    private final Object[][] data;
    private final Double target;

    /**
     * Creates input without a target grade.
     *
     * @param data table rows of {name, total, earned, weight}; cells may be {@code null}
     */
    public GradeCalculatorInputData(Object[][] data) {
        this(data, null);
    }

    /**
     * Creates input with a target grade.
     *
     * @param data   table rows of {name, total, earned, weight}; cells may be {@code null}
     * @param target the final grade the student wants, or {@code null}
     */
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
