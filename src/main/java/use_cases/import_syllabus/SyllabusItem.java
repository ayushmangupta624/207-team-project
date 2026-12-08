package use_cases.import_syllabus;

/**
 * One deadline extracted from a syllabus.
 *
 * @param name   the assessment name
 * @param date   ISO date ({@code YYYY-MM-DD})
 * @param weight percent of the course grade, or {@code null} if the syllabus did not say
 */
public record SyllabusItem(String name, String date, Double weight) {
}
