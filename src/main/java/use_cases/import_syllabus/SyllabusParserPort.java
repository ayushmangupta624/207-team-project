package use_cases.import_syllabus;

import java.util.List;

/** Parses raw syllabus content into assessment rows. */
public interface SyllabusParserPort {
    /** @param text raw plain text or CSV content
     *  @return parsed assessment rows in source order */
    List<SyllabusItem> parse(String text);

    /** @param text raw source content
     *  @return count of non-blank lines that could not be parsed */
    int countSkippedLines(String text);
}
