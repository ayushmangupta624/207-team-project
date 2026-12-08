package use_cases.import_syllabus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entities.Event;
import use_cases.common.DataAccessException;

class ImportSyllabusInteractorTest {
    @Test
    void previewsWithoutSavingAndConfirmSkipsDuplicatesAndReportsFailures() {
        final FakeDataAccess data = new FakeDataAccess();
        final FakePresenter presenter = new FakePresenter();
        final ImportSyllabusInteractor interactor = new ImportSyllabusInteractor(data, presenter,
                new SyllabusParser(2026), request -> "Essay, 2026-10-14, 15%\nLab, 2026-10-16, 20%");

        final SyllabusPreview preview = interactor.preview(
                new SyllabusSourceRequest(SyllabusSourceRequest.Kind.SAMPLE, "c1", null));
        assertEquals(2, preview.items().size());
        assertTrue(data.events.isEmpty());

        final Event duplicate = new Event("existing", "Essay", "2026-10-14", false, "c1", null);
        data.events.add(duplicate);
        data.failName = "Lab";
        final SyllabusImportResult result = interactor.confirm(
                new ConfirmSyllabusImportInputData("c1", preview.items()));

        assertEquals(new SyllabusImportResult(0, 1, 1), result);
        assertEquals(1, data.events.size());
    }

    @Test
    void importsConfirmedRowsWithGradeWeights() {
        final FakeDataAccess data = new FakeDataAccess();
        final FakePresenter presenter = new FakePresenter();
        final ImportSyllabusInteractor interactor = new ImportSyllabusInteractor(data, presenter,
                new SyllabusParser(2026), request -> "Essay, 2026-10-14, 15%");
        final var preview = interactor.preview(new SyllabusSourceRequest(
                SyllabusSourceRequest.Kind.SAMPLE, "c1", null));
        final var result = interactor.confirm(new ConfirmSyllabusImportInputData("c1", preview.items()));
        assertEquals(new SyllabusImportResult(1, 0, 0), result);
        assertEquals(15.0, data.events.getFirst().getGrade().orElseThrow().getWeight());
        assertEquals(1, presenter.success.importedNames().size());
    }

    private static final class FakeDataAccess implements ImportSyllabusDataAccessInterface {
        private final List<Event> events = new ArrayList<>();
        private String failName;
        @Override public boolean courseExists(String courseId) { return "c1".equals(courseId); }
        @Override public void saveAll(List<Event> toSave) { events.addAll(toSave); }
        @Override public void save(Event event) {
            if (event.getName().equals(failName)) {
                throw new DataAccessException("simulated row failure");
            }
            events.add(event);
        }
        @Override public List<Event> findAllEvents() { return new ArrayList<>(events); }
    }

    private static final class FakePresenter implements ImportSyllabusOutputBoundary {
        private ImportSyllabusOutputData success;
        @Override public void prepareSuccessView(ImportSyllabusOutputData result) { success = result; }
        @Override public void prepareFailView(String message) { }
    }
}
