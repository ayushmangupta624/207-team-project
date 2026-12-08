package use_cases.import_syllabus;

/** Two-step import boundary: preview first, then persist only confirmed rows. */
public interface SyllabusImportInputBoundary {
    /** Reads and parses without saving any events. */
    SyllabusPreview preview(SyllabusSourceRequest request);

    /** Saves the selected, editable preview rows and reports duplicate/failure counts. */
    SyllabusImportResult confirm(ConfirmSyllabusImportInputData input);
}
