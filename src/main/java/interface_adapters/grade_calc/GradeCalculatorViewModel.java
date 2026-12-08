package interface_adapters.grade_calc;

import use_cases.grade_calc.GradeCalculatorOutputData;

import java.util.ArrayList;
import java.util.List;

public class GradeCalculatorViewModel {
    private final List<GradeCalculatorViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "grade calculator";

    private GradeCalculatorState state = new GradeCalculatorState();

    public GradeCalculatorState getState() {
        return this.state;
    }

    public void setState(GradeCalculatorState state) {
        this.state = state;
    }

    public void addListener(GradeCalculatorViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyTableChanged() {
        for (GradeCalculatorViewModelListener listener : listeners) {
            listener.tableChanged();
        }
    }

    public void notifyGradesChanged(GradeCalculatorOutputData response) {
        for (GradeCalculatorViewModelListener listener : listeners) {
            listener.gradesChanged(response.getPredicted(), response.getAverage(), response.getRequired());
        }
    }

    public void notifyError(String error) {
        for (GradeCalculatorViewModelListener listener : listeners) {
            listener.errorRisen(error);
        }
    }
}
