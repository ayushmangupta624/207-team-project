package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CourseGradeInfoCharacterizationTest {

    @Test
    void courseKeepsItsIdentityAndValidatesColour() {
        Course course = new Course("207", "CSC207H1", "Software Design", "#123aBC");

        assertEquals("207", course.getId());
        assertEquals("CSC207H1", course.getCode());
        assertEquals("#123aBC", course.getColourHex());
        assertThrows(IllegalArgumentException.class,
                () -> course.setColourHex("blue"));
    }

    @Test
    void gradeInfoAllowsUnmarkedWorkAndRejectsInvalidValues() {
        GradeInfo grade = new GradeInfo(25.0, 80.0, null);
        assertEquals(25.0, grade.getWeight());
        assertEquals(80.0, grade.getTotal());

        assertThrows(IllegalArgumentException.class,
                () -> new GradeInfo(100.01, 80.0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeInfo(25.0, 0.0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeInfo(25.0, 80.0, -1.0));
    }
}
