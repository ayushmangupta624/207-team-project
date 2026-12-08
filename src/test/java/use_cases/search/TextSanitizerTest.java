package use_cases.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextSanitizerTest {
    @Test
    void removesPunctuationAndNormalizesWords() {
        assertEquals("csc207quiz 1", TextSanitizer.sanitize(" CSC207—Quiz!  1 "));
        assertEquals(java.util.List.of("csc207", "quiz"), TextSanitizer.words("CSC207, Quiz!"));
        assertEquals(java.util.List.of(), TextSanitizer.words("  ---  "));
    }
}
