package frameworks_and_drivers.data_access.syllabus;

import use_cases.import_syllabus.SyllabusSource;
import use_cases.import_syllabus.SyllabusSourceRequest;

/** Factory that selects a source Strategy from the user's import choice. */
public final class SyllabusSourceFactory {
    private final SyllabusSource sample = new SampleSyllabusSource();
    private final SyllabusSource file = new TextFileSyllabusSource();
    private final SyllabusSource quercus;

    /** @param quercus Quercus API source strategy */
    public SyllabusSourceFactory(SyllabusSource quercus) { this.quercus = quercus; }

    /** @param kind requested source kind
     *  @return the corresponding source strategy */
    public SyllabusSource create(SyllabusSourceRequest.Kind kind) {
        return switch (kind) {
            case SAMPLE -> sample;
            case FILE -> file;
            case QUERCUS -> quercus;
        };
    }
}
