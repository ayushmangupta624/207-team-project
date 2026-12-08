package use_cases.import_syllabus;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts assessment deadlines from syllabus text pasted by the user.
 *
 * <p>Each line is scanned for a date (ISO {@code 2026-10-15}, {@code Oct 15},
 * {@code October 15, 2026} or {@code 15 October}) and an optional weight such as
 * {@code 15%}. Whatever remains on the line is the assessment name. Lines without a
 * recognisable date are ignored and counted so the user can be told.</p>
 */
public final class SyllabusParser implements SyllabusParserPort {
    private static final Pattern ISO_DATE = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})");
    private static final Pattern SLASH_DATE = Pattern.compile("\\b(\\d{1,2})/(\\d{1,2})/(\\d{4})\\b");
    private static final Pattern MONTH_DAY = Pattern.compile(
            "(?i)\\b(jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*\\.?\\s+(\\d{1,2})(?:st|nd|rd|th)?"
                    + "(?:,?\\s*(\\d{4}))?");
    private static final Pattern DAY_MONTH = Pattern.compile(
            "(?i)\\b(\\d{1,2})(?:st|nd|rd|th)?\\s+(jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*\\.?"
                    + "(?:,?\\s*(\\d{4}))?");
    private static final Pattern WEIGHT = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*%");
    private static final Pattern CSV_WEIGHT = Pattern.compile(",\\s*(\\d+(?:\\.\\d+)?)\\s*$");
    private static final Pattern NOISE = Pattern.compile("(?i)\\b(due|on|by|worth|weight|date)\\b|[|,:;\\-\\u2013\\u2014()\\[\\]]+");
    private static final int DECEMBER = 12;

    private final int defaultYear;

    /**
     * Creates a parser that assumes the current year when a date has none.
     */
    public SyllabusParser() {
        this(LocalDate.now().getYear());
    }

    /**
     * Creates a parser with an explicit default year (useful for tests).
     *
     * @param defaultYear year to use when a date has none
     */
    public SyllabusParser(int defaultYear) {
        this.defaultYear = defaultYear;
    }

    /**
     * Parses the text.
     *
     * @param text syllabus text, one assessment per line
     * @return the items found, in order
     */
    public List<SyllabusItem> parse(String text) {
        final List<SyllabusItem> items = new ArrayList<>();
        if (text == null) {
            return items;
        }
        for (String rawLine : text.split("\\R")) {
            final String line = normalizeWeightWords(rawLine.trim());
            if (line.isEmpty()) {
                continue;
            }
            parseLine(line).ifPresent(items::add);
        }
        return items;
    }

    /**
     * Counts the non-blank lines that did not produce an item.
     *
     * @param text the same text given to {@link #parse(String)}
     * @return number of skipped lines
     */
    public int countSkippedLines(String text) {
        if (text == null) {
            return 0;
        }
        int skipped = 0;
        for (String rawLine : text.split("\\R")) {
            final String line = normalizeWeightWords(rawLine.trim());
            if (!line.isEmpty() && parseLine(line).isEmpty()) {
                skipped++;
            }
        }
        return skipped;
    }

    private Optional<SyllabusItem> parseLine(String line) {
        if (line.matches("(?i)^\\s*(name|assignment|assessment|title)\\s*[,;\\t].*(due[_ ]?date|date).*")) {
            return Optional.empty();
        }
        String remaining = line;
        String date = null;

        Matcher m = ISO_DATE.matcher(remaining);
        if (m.find()) {
            date = toIso(m.group(1), m.group(2), m.group(3));
            remaining = remaining.replace(m.group(), " ");
        } else {
            m = SLASH_DATE.matcher(remaining);
            if (m.find()) {
                date = toIso(m.group(3), m.group(2), m.group(1));
                remaining = remaining.replace(m.group(), " ");
            }
        }
        if (date == null) {
            m = MONTH_DAY.matcher(remaining);
            if (m.find()) {
                date = toIso(m.group(3), monthNumber(m.group(1)), m.group(2));
                remaining = remaining.replace(m.group(), " ");
            } else {
                m = DAY_MONTH.matcher(remaining);
                if (m.find()) {
                    date = toIso(m.group(3), monthNumber(m.group(2)), m.group(1));
                    remaining = remaining.replace(m.group(), " ");
                }
            }
        }
        if (date == null) {
            return Optional.empty();
        }

        Double weight = null;
        final Matcher w = WEIGHT.matcher(remaining);
        if (w.find()) {
            weight = Double.parseDouble(w.group(1));
            remaining = remaining.replace(w.group(), " ");
        } else {
            final Matcher csvWeight = CSV_WEIGHT.matcher(remaining);
            if (csvWeight.find()) {
                weight = Double.parseDouble(csvWeight.group(1));
                remaining = remaining.substring(0, csvWeight.start()) + " ";
            }
        }

        final String name = NOISE.matcher(remaining).replaceAll(" ").replaceAll("\\s+", " ").trim();
        if (name.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SyllabusItem(name, date, weight));
    }

    private static String normalizeWeightWords(String line) {
        return line.replaceAll("(?i)(\\d+(?:\\.\\d+)?)\\s*(?:percent|per cent)\\b", "$1%");
    }

    private String toIso(String year, String month, String day) {
        final int y = year == null ? defaultYear : Integer.parseInt(year);
        final int mo = Integer.parseInt(month);
        final int d = Integer.parseInt(day);
        try {
            return LocalDate.of(y, mo, d).toString();
        } catch (DateTimeException ex) {
            return null;
        }
    }

    private static String monthNumber(String name) {
        final String prefix = name.substring(0, Math.min(3, name.length())).toLowerCase(Locale.ROOT);
        for (int i = 1; i <= DECEMBER; i++) {
            final String display = Month.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                    .toLowerCase(Locale.ROOT);
            if (display.startsWith(prefix)) {
                return String.valueOf(i);
            }
        }
        return "1";
    }
}
