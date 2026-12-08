package use_cases.grade_calc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GradeCalculatorTargetTest {

    private GradeCalculatorOutputData result;
    private String error;
    private GradeCalculatorInteractor interactor;

    @BeforeEach
    void setUp() {
        interactor = new GradeCalculatorInteractor(new GradeCalculatorOutputBoundary() {
            @Override
            public void prepareSuccessView(GradeCalculatorOutputData response) {
                result = response;
            }

            @Override
            public void prepareFailView(String message) {
                error = message;
            }
        });
    }

    private static final Object[][] ROWS = {
            {"Midterm", 100.0, 80.0, 40.0},  // marked: 80% on 40% of the course
            {"Final", 100.0, null, 60.0},    // not marked yet
    };

    @Test
    void requiredAverageOnRemainingWeight() {
        interactor.calculate(new GradeCalculatorInputData(ROWS, 85.0));

        // 32 of 85 points earned so far; need 53 more from the remaining 60% -> 88.33%
        assertEquals(88.333, result.getRequired(), 0.001);
        assertEquals(80.0, result.getAverage(), 0.001);
    }

    @Test
    void noTargetMeansNoRequirement() {
        interactor.calculate(new GradeCalculatorInputData(ROWS, null));

        assertNull(result.getRequired());
    }

    @Test
    void nothingRemainingMeansNoRequirement() {
        Object[][] allMarked = {{"Everything", 100.0, 90.0, 100.0}};
        interactor.calculate(new GradeCalculatorInputData(allMarked, 85.0));

        assertNull(result.getRequired());
    }

    @Test
    void rejectsTargetOutOfRange() {
        interactor.calculate(new GradeCalculatorInputData(ROWS, 120.0));

        assertEquals("Target grade must be between 0 and 100.", error);
    }
}
