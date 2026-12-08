package use_cases.import_syllabus;

import java.util.List;

/** User-confirmed, possibly edited syllabus rows. */
public record ConfirmSyllabusImportInputData(String courseId, List<SyllabusItem> items) {
    public ConfirmSyllabusImportInputData { items = List.copyOf(items); }
}
