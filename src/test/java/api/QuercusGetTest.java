package api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Event;
import org.junit.jupiter.api.Test;

import java.util.List;

class QuercusGetTest {

    @Test
    void parsesAssignmentsWithWeightsSplitByPoints() {
        String json = "[{\"group_weight\": 30, \"assignments\": ["
                + "{\"id\": 11, \"name\": \"A1\", \"due_at\": \"2026-10-01T16:00:00Z\", \"points_possible\": 10},"
                + "{\"id\": 12, \"name\": \"A2\", \"due_at\": \"2026-10-15T16:00:00Z\", \"points_possible\": 20},"
                + "{\"id\": 13, \"name\": \"No due date\", \"due_at\": null, \"points_possible\": 5}"
                + "]},"
                + "{\"group_weight\": 0, \"assignments\": ["
                + "{\"id\": 21, \"name\": \"Survey\", \"due_at\": \"2026-11-01T16:00:00Z\", \"points_possible\": null}"
                + "]}]";

        List<Event> events = QuercusGet.parseAssignments("7", json, true);

        assertEquals(3, events.size());
        Event a1 = events.get(0);
        assertEquals("quercus-11", a1.getId());
        assertEquals("7", a1.getCourseID());
        assertEquals("2026-10-01", a1.getDate());
        // 30% split 10:20:5 by points across the whole group, including the undated assignment
        assertEquals(30.0 * 10 / 35, a1.getGrade().orElseThrow().getWeight(), 1e-9);
        assertEquals(30.0 * 20 / 35, events.get(1).getGrade().orElseThrow().getWeight(), 1e-9);
        assertFalse(events.get(2).isGraded());

        // the same groups in a course that doesn't weight them: weights unknown, so ungraded
        assertTrue(QuercusGet.parseAssignments("7", json, false).stream().noneMatch(Event::isGraded));
    }

    @Test
    void findsCoursesThatWeightAssignmentGroups() {
        String json = "[{\"id\": 1, \"apply_assignment_group_weights\": true},"
                + "{\"id\": 2, \"apply_assignment_group_weights\": false},"
                + "{\"id\": 3}]";

        assertEquals(java.util.Set.of("1"), QuercusGet.parseWeightedCourseIds(json));
    }
}
