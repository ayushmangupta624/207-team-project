package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EventCharacterizationTest {

    @Test
    void trimsNamesAndTreatsPersonalEventsAsCourseLess() {
        Event event = new Event("p1", "  Dentist  ", "2026-12-08", false,
                Event.PERSONAL_COURSE_ID, null);

        assertEquals("Dentist", event.getName());
        assertEquals(Event.PERSONAL_COURSE_ID, event.getCourseID());
        assertTrue(event.isPersonal());
        assertFalse(event.isGraded());
    }

    @Test
    void markedGradeCompletesEventAndCannotBeUncompleted() {
        Event event = new Event("e1", "Midterm", "2026-12-08", false, "207",
                new GradeInfo(20.0, 50.0, 40.0));

        assertTrue(event.isCompleted());
        assertEquals(80.0, event.getGrade().orElseThrow().getPercent());
        assertThrows(IllegalArgumentException.class, () -> event.markCompleted(false));
    }

    @Test
    void rejectsBlankNamesInvalidDatesAndGradedPersonalEvents() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("e1", "  ", "2026-12-08", false, "207", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Event("e2", "Quiz", "2026-02-30", false, "207", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Event("e3", "Quiz", "2026-12-08", false, null,
                        new GradeInfo(10.0, 10.0, null)));
    }
}
