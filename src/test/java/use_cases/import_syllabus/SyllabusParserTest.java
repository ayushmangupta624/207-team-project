package use_cases.import_syllabus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

class SyllabusParserTest {
    private final SyllabusParser parser = new SyllabusParser(2026);

    @Test
    void parsesTolerantDateAndWeightExamples() {
        final List<SyllabusItem> items = parser.parse(String.join("\n",
                "Essay due Oct 14 worth 15 percent",
                "Midterm, 2026-10-15, 25%",
                "Lab report, 14/10/2026, 10%",
                "Quiz, 2026-10-17, 5",
                "Header, Due date, Weight",
                "junk line"));

        assertEquals(List.of(
                new SyllabusItem("Essay", "2026-10-14", 15.0),
                new SyllabusItem("Midterm", "2026-10-15", 25.0),
                new SyllabusItem("Lab report", "2026-10-14", 10.0),
                new SyllabusItem("Quiz", "2026-10-17", 5.0)), items);
        assertEquals(2, parser.countSkippedLines("Header, Due date, Weight\njunk line"));
    }

    @Test
    void allowsMissingWeightAndSkipsMalformedDates() {
        final List<SyllabusItem> items = parser.parse("Reading 2026-10-12\nBad date 2026-02-31 10%\n...");
        assertEquals(1, items.size());
        assertEquals("Reading", items.getFirst().name());
        assertNull(items.getFirst().weight());
        assertEquals(2, parser.countSkippedLines("Bad date 2026-02-31 10%\n..."));
    }
}
