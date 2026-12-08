package use_cases.import_syllabus;

/**
 * Output boundary for the import-syllabus use case.
 */
public interface ImportSyllabusOutputBoundary {

    /**
     * Called when at least one deadline was imported.
     *
     * @param outputData what was imported
     */
    void prepareSuccessView(ImportSyllabusOutputData outputData);

    /**
     * Called when nothing could be imported or storage failed.
     *
     * @param errorMessage a message suitable for showing to the user
     */
    void prepareFailView(String errorMessage);
}
