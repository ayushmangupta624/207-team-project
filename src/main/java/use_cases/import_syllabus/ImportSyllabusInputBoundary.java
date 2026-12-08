package use_cases.import_syllabus;

/**
 * Input boundary for importing deadlines and grade weights from a syllabus.
 */
public interface ImportSyllabusInputBoundary {

    /**
     * Parses the syllabus text and stores one event per recognised deadline.
     *
     * @param inputData the course and the pasted text
     */
    void execute(ImportSyllabusInputData inputData);
}
