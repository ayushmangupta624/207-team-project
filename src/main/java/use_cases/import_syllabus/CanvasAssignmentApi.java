package use_cases.import_syllabus;

/** Port for retrieving course assignments from the Quercus/Canvas API. */
public interface CanvasAssignmentApi {
    /** @param courseId Canvas course id
     *  @return normalized parser input as one CSV-style row per assignment
     *  @throws SyllabusSourceException for missing credentials, network, or API failures */
    String fetchAssignments(String courseId) throws SyllabusSourceException;
}
