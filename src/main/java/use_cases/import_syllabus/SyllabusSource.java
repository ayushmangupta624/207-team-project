package use_cases.import_syllabus;

/** Boundary for reading syllabus content from a file, fixture, or remote course service. */
public interface SyllabusSource {
    /** @param request source selection and course context
     *  @return raw text for the parser
     *  @throws SyllabusSourceException if the source cannot be read */
    String read(SyllabusSourceRequest request) throws SyllabusSourceException;
}
