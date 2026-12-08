package use_cases.import_syllabus;

/** Describes where an import should read its raw syllabus content. */
public record SyllabusSourceRequest(Kind kind, String courseId, String location) {
    /** Supported source kinds. */
    public enum Kind { SAMPLE, FILE, QUERCUS }
}
