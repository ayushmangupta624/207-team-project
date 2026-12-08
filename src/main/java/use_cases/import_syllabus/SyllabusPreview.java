package use_cases.import_syllabus;

import java.util.List;

/** Parsed rows presented for user review before any event is saved. */
public record SyllabusPreview(List<SyllabusItem> items, int skippedLines) {
    public SyllabusPreview { items = List.copyOf(items); }
}
