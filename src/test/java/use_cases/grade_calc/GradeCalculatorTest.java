package use_cases.grade_calc;

import entities.Assessment;
import frameworks_and_drivers.data_access.InMemoryGradeCalculatorDataAccess;
import org.junit.jupiter.api.Test;

class GradeCalculatorTest {

    @Test
    void calculateAverage() throws Exception {
        GradeCalculatorDataAccessInterface testData = new InMemoryGradeCalculatorDataAccess();

    }
}
