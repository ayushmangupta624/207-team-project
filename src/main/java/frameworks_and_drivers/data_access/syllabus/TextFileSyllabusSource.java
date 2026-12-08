package frameworks_and_drivers.data_access.syllabus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import use_cases.import_syllabus.SyllabusSource;
import use_cases.import_syllabus.SyllabusSourceException;
import use_cases.import_syllabus.SyllabusSourceRequest;

/** Strategy that loads a user-selected plain text or CSV syllabus file. */
public final class TextFileSyllabusSource implements SyllabusSource {
    @Override
    public String read(SyllabusSourceRequest request) throws SyllabusSourceException {
        if (request.location() == null || request.location().isBlank()) {
            throw new SyllabusSourceException("Choose a syllabus text or CSV file.");
        }
        try {
            return Files.readString(Path.of(request.location()), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ex) {
            throw new SyllabusSourceException("Could not read the selected syllabus file.", ex);
        }
    }
}
