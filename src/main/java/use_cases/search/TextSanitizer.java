package use_cases.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Normalizes searchable text while preserving Unicode letters, digits, and spaces. */
public final class TextSanitizer {
    private TextSanitizer() { }

    /** Lowercases text and removes punctuation while keeping word boundaries. */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        final String lower = text.toLowerCase(Locale.ROOT);
        final StringBuilder result = new StringBuilder();
        boolean previousSpace = true;
        for (int offset = 0; offset < lower.length();) {
            final int codePoint = lower.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (Character.isLetterOrDigit(codePoint)) {
                result.appendCodePoint(codePoint);
                previousSpace = false;
            } else if (Character.isWhitespace(codePoint) && !previousSpace) {
                result.append(' ');
                previousSpace = true;
            }
        }
        if (!result.isEmpty() && result.charAt(result.length() - 1) == ' ') {
            result.setLength(result.length() - 1);
        }
        return result.toString();
    }

    /** @return each Unicode code point in the sanitized text */
    public static List<Integer> letters(String text) {
        return sanitize(text).codePoints().boxed().toList();
    }

    /** @return sanitized words; all-space or punctuation-only text produces no words */
    public static List<String> words(String text) {
        final String cleaned = sanitize(text);
        if (cleaned.isEmpty()) {
            return List.of();
        }
        final List<String> result = new ArrayList<>();
        for (String word : cleaned.split(" ")) {
            if (!word.isEmpty()) {
                result.add(word);
            }
        }
        return List.copyOf(result);
    }
}
