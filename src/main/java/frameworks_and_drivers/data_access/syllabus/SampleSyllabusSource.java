package frameworks_and_drivers.data_access.syllabus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import use_cases.import_syllabus.SyllabusSource;
import use_cases.import_syllabus.SyllabusSourceException;
import use_cases.import_syllabus.SyllabusSourceRequest;

/** Offline Strategy that reads the bundled sample syllabus fixture. */
public final class SampleSyllabusSource implements SyllabusSource {
    @Override
    public String read(SyllabusSourceRequest request) throws SyllabusSourceException {
        try (var stream = SampleSyllabusSource.class.getResourceAsStream("/sample-syllabus.txt")) {
            if (stream == null) {
                throw new SyllabusSourceException("The bundled sample syllabus is missing.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new SyllabusSourceException("Could not load the bundled sample syllabus.", ex);
        }
    }
}
