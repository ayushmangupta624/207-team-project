package use_cases.import_syllabus;

/** Friendly boundary exception for syllabus source failures. */
public class SyllabusSourceException extends Exception {
    /** @param message user-displayable failure description */
    public SyllabusSourceException(String message) { super(message); }

    /** @param message user-displayable failure description
     *  @param cause underlying cause */
    public SyllabusSourceException(String message, Throwable cause) { super(message, cause); }
}
