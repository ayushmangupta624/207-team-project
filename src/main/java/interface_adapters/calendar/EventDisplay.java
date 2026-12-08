package interface_adapters.calendar;

import java.util.List;

/**
 * An event as the view needs it. Produced by presenters from {@code Event} entities so the
 * Swing code never touches the entity layer.
 *
 * @param id         event id
 * @param name       title
 * @param date       ISO date ({@code YYYY-MM-DD})
 * @param courseId   course id or {@code "ID-Personal"}
 * @param courseCode short course code or {@code "Personal"}
 * @param colourHex  colour of the course
 * @param completed  whether it is done
 * @param graded     whether it carries a grade
 * @param weight     weight in percent, or {@code null}
 * @param total      maximum mark, or {@code null}
 * @param earned     earned mark, or {@code null}
 * @param categories human-readable category labels, e.g. "Academic, Marked, Completed"
 */
public record EventDisplay(String id,
                           String name,
                           String date,
                           String courseId,
                           String courseCode,
                           String colourHex,
                           boolean completed,
                           boolean graded,
                           Double weight,
                           Double total,
                           Double earned,
                           List<String> categories) {

    private static final double PERCENT = 100.0;

    /**
     * A one-line grade summary such as {@code "42/50 (84.0%), 25% of course"}.
     *
     * @return the summary, or {@code "—"} if ungraded
     */
    public String gradeSummary() {
        if (!graded) {
            return "\u2014";
        }
        final StringBuilder sb = new StringBuilder();
        if (earned != null) {
            sb.append(trim(earned)).append('/').append(trim(total))
              .append(String.format(" (%.1f%%)", earned / total * PERCENT));
        } else {
            sb.append("not marked yet");
        }
        sb.append(", ").append(trim(weight)).append("% of course");
        return sb.toString();
    }

    private static String trim(Double value) {
        if (value == null) {
            return "?";
        }
        return value == Math.rint(value) ? String.valueOf(value.longValue()) : String.valueOf(value);
    }
}
