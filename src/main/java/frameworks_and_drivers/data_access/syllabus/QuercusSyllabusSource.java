package frameworks_and_drivers.data_access.syllabus;

import use_cases.import_syllabus.CanvasAssignmentApi;
import use_cases.import_syllabus.SyllabusSource;
import use_cases.import_syllabus.SyllabusSourceException;
import use_cases.import_syllabus.SyllabusSourceRequest;

/** Adapter that turns Quercus assignment API responses into syllabus parser input. */
public final class QuercusSyllabusSource implements SyllabusSource {
    private final CanvasAssignmentApi api;

    /** @param api injected API client */
    public QuercusSyllabusSource(CanvasAssignmentApi api) { this.api = api; }

    @Override
    public String read(SyllabusSourceRequest request) throws SyllabusSourceException {
        if (request.courseId() == null || request.courseId().isBlank()) {
            throw new SyllabusSourceException("Choose a Quercus course before importing assignments.");
        }
        return api.fetchAssignments(request.courseId());
    }
}
