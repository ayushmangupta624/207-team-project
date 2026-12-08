package use_cases.import_quercus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import interface_adapters.import_quercus.ImportQuercusPresenter;
import interface_adapters.import_quercus.ImportQuercusViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class ImportQuercusInteractorTest {

    private final Course course = new Course("1", "CSC207", "Software Design", "#0000FF");
    private final Map<String, Event> stored = new HashMap<>();
    private final List<Course> storedCourses = new ArrayList<>();
    private ImportQuercusViewModel viewModel;

    private final ImportQuercusDataAccessInterface dataAccess = new ImportQuercusDataAccessInterface() {
        @Override
        public void saveCourses(List<Course> courses) {
            storedCourses.addAll(courses);
        }

        @Override
        public void saveEvents(List<Event> events) {
            events.forEach(e -> stored.put(e.getId(), e));
        }

        @Override
        public Optional<Event> findEvent(String eventId) {
            return Optional.ofNullable(stored.get(eventId));
        }
    };

    @BeforeEach
    void setUp() {
        viewModel = new ImportQuercusViewModel();
    }

    private void runImport(QuercusGateway gateway) {
        new ImportQuercusInteractor(gateway, dataAccess, new ImportQuercusPresenter(viewModel)).execute();
    }

    private QuercusGateway gatewayReturning(Event... assignments) {
        return new QuercusGateway() {
            @Override
            public List<Course> fetchCourses() {
                return List.of(course);
            }

            @Override
            public List<Event> fetchAssignments(String courseId) {
                return List.of(assignments);
            }
        };
    }

    @Test
    void storesCoursesAndAssignments() {
        runImport(gatewayReturning(
                new Event("quercus-1", "A1", "2026-12-01", false, "1", new GradeInfo(10.0, 20.0, null))));

        assertTrue(viewModel.isSuccessful());
        assertEquals("Imported 1 course(s) and 1 assignment(s) from Quercus.", viewModel.getMessage());
        assertEquals(List.of(course), storedCourses);
        assertEquals("A1", stored.get("quercus-1").getName());
    }

    @Test
    void reimportKeepsCompletionAndMark() {
        stored.put("quercus-1", new Event("quercus-1", "A1", "2026-12-01", true, "1",
                new GradeInfo(10.0, 20.0, 18.0)));

        // Quercus moved the due date and changed the weight
        runImport(gatewayReturning(
                new Event("quercus-1", "A1", "2026-12-03", false, "1", new GradeInfo(15.0, 20.0, null))));

        Event updated = stored.get("quercus-1");
        assertEquals("2026-12-03", updated.getDate());
        assertEquals(15.0, updated.getGrade().orElseThrow().getWeight());
        assertEquals(18.0, updated.getGrade().orElseThrow().getEarned());
        assertTrue(updated.isCompleted());
    }

    @Test
    void reimportKeepsWeightEnteredByStudent() {
        // student entered the weight from the syllabus; Quercus doesn't know it
        stored.put("quercus-1", new Event("quercus-1", "A1", "2026-12-01", false, "1",
                new GradeInfo(10.0, 20.0, null)));

        runImport(gatewayReturning(new Event("quercus-1", "A1", "2026-12-02", false, "1", null)));

        Event updated = stored.get("quercus-1");
        assertEquals("2026-12-02", updated.getDate());
        assertEquals(10.0, updated.getGrade().orElseThrow().getWeight());
    }

    @Test
    void reportsNetworkFailureWithoutSaving() {
        runImport(new QuercusGateway() {
            @Override
            public List<Course> fetchCourses() throws IOException {
                throw new IOException("Quercus returned HTTP 401 (check your API token)");
            }

            @Override
            public List<Event> fetchAssignments(String courseId) {
                return List.of();
            }
        });

        assertFalse(viewModel.isSuccessful());
        assertEquals("Could not reach Quercus: Quercus returned HTTP 401 (check your API token)",
                viewModel.getMessage());
        assertTrue(storedCourses.isEmpty());
    }
}
