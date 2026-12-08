package frameworks_and_drivers.data_access.syllabus;

import use_cases.import_syllabus.SyllabusSource;
import use_cases.import_syllabus.SyllabusSourceException;
import use_cases.import_syllabus.SyllabusSourceRequest;

/** Factory-backed source selector that delegates each request to the matching Strategy. */
public final class SelectingSyllabusSource implements SyllabusSource {
    private final SyllabusSourceFactory factory;

    /** @param factory source selection factory */
    public SelectingSyllabusSource(SyllabusSourceFactory factory) { this.factory = factory; }

    @Override
    public String read(SyllabusSourceRequest request) throws SyllabusSourceException {
        return factory.create(request.kind()).read(request);
    }
}
