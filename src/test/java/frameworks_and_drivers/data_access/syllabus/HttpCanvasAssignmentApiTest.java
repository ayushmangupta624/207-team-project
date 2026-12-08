package frameworks_and_drivers.data_access.syllabus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import use_cases.import_syllabus.SyllabusSourceException;

class HttpCanvasAssignmentApiTest {
    @Test
    void adaptsRecordedCanvasAssignmentGroupsAndAssignments() {
        final String groups = "[{\"group_weight\":60,\"assignments\":[{\"id\":1},{\"id\":2}]}]";
        final String assignments = "[{\"id\":1,\"name\":\"Essay\",\"due_at\":\"2026-10-14T23:59:00Z\"},"
                + "{\"id\":2,\"name\":\"Quiz\",\"due_at\":\"2026-10-15T23:59:00Z\"},"
                + "{\"id\":3,\"name\":\"No due date\",\"due_at\":null}]";

        final String rows = HttpCanvasAssignmentApi.toSyllabusRows(groups, assignments);

        assertTrue(rows.contains("Essay, 2026-10-14, 30.0%"));
        assertTrue(rows.contains("Quiz, 2026-10-15, 30.0%"));
        assertEquals(2, rows.lines().count());
    }

    @Test
    void reportsMissingTokenWithoutMakingNetworkRequest() {
        final var api = new HttpCanvasAssignmentApi(" ");
        assertThrows(SyllabusSourceException.class, () -> api.fetchAssignments("123"));
    }
}
