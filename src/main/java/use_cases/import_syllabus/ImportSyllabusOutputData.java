package use_cases.import_syllabus;

import java.util.List;

/**
 * Result of a syllabus import.
 *
 * @param importedNames the names of the events that were created, in order
 * @param skippedLines  how many non-blank lines had no recognisable date
 */
public record ImportSyllabusOutputData(List<String> importedNames, int skippedLines) {
}
