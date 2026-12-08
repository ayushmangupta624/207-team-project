package use_cases.import_syllabus;

/**
 * Input for importing deadlines from a syllabus.
 *
 * @param courseId     the course the deadlines belong to
 * @param syllabusText the pasted syllabus text
 */
public record ImportSyllabusInputData(String courseId, String syllabusText) {
}
