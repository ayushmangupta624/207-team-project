package use_cases.grade_calc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GradeCalculatorInteractorCharacterizationTest {

    @Test
    void calculatesRunningPredictedAndRequiredGrades() {
        ResultCapture capture = new ResultCapture();
        GradeCalculatorInteractor interactor = new GradeCalculatorInteractor(capture);

        interactor.calculate(new GradeCalculatorInputData(new Object[][]{
                {"Midterm", 50.0, 40.0, 40.0},
                {"Final", 100.0, null, 60.0}
        }, 80.0));

        assertEquals(80.0, capture.result.getAverage(), 1e-9);
        assertEquals(80.0, capture.result.getPredicted(), 1e-9);
        assertEquals(40.0, capture.result.getWeightCompleted(), 1e-9);
        assertEquals(80.0, capture.result.getRequiredAverage(), 1e-9);
    }

    @Test
    void skipsIncompleteRowsAndFailsWhenTotalWeightExceedsOneHundred() {
        ResultCapture capture = new ResultCapture();
        GradeCalculatorInteractor interactor = new GradeCalculatorInteractor(capture);

        interactor.calculate(new GradeCalculatorInputData(new Object[][]{
                {"Blank", null, null, null},
                {"A", 10.0, 8.0, 60.0},
                {"B", 10.0, null, 50.0}
        }));

        assertTrue(capture.error.contains("more than 100%"));
        assertNull(capture.result);
    }

    @Test
    void handlesNoMarksAndWeightsThatDoNotUseTheWholeCourseGrade() {
        ResultCapture empty = new ResultCapture();
        new GradeCalculatorInteractor(empty).calculate(new GradeCalculatorInputData(new Object[][]{
                {"Final", 100.0, null, 25.0}
        }, 75.0));
        assertEquals(0.0, empty.result.getAverage(), 1e-9);
        assertEquals(0.0, empty.result.getWeightCompleted(), 1e-9);
        assertEquals(75.0, empty.result.getRequiredAverage(), 1e-9);

        ResultCapture partial = new ResultCapture();
        new GradeCalculatorInteractor(partial).calculate(new GradeCalculatorInputData(new Object[][]{
                {"Midterm", 20.0, 10.0, 30.0},
                {"Final", 80.0, null, 30.0}
        }, 80.0));
        assertEquals(50.0, partial.result.getAverage(), 1e-9);
        assertEquals(30.0, partial.result.getWeightCompleted(), 1e-9);
        assertEquals((80.0 - 15.0) / 70.0 * 100.0,
                partial.result.getRequiredAverage(), 1e-9);
    }

    @Test
    void rejectsInvalidNumericCellsAndOutOfRangeTargets() {
        ResultCapture badNumber = new ResultCapture();
        new GradeCalculatorInteractor(badNumber).calculate(new GradeCalculatorInputData(new Object[][]{
                {"Midterm", "abc", 8.0, 50.0}
        }));
        assertTrue(badNumber.error.contains("must be a number"));

        ResultCapture badTarget = new ResultCapture();
        new GradeCalculatorInteractor(badTarget).calculate(new GradeCalculatorInputData(
                new Object[][]{{"Midterm", 10.0, 8.0, 50.0}}, Double.NaN));
        assertTrue(badTarget.error.contains("between 0 and 100"));
    }

    private static final class ResultCapture implements GradeCalculatorOutputBoundary {
        private GradeCalculatorOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(GradeCalculatorOutputData response) {
            result = response;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}
