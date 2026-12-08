package use_cases.import_syllabus;

/** Counts reported after confirmed rows are processed. */
public record SyllabusImportResult(int added, int duplicatesSkipped, int failed) { }
