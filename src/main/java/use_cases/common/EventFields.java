package use_cases.common;

/**
 * The raw, not-yet-validated values a user enters when adding or editing an event.
 * Shared by the add and edit use cases so their validation stays identical.
 *
 * @param name      event title
 * @param date      ISO date string ({@code YYYY-MM-DD})
 * @param courseId  course id, or {@code null}/{@code "ID-Personal"} for a personal event
 * @param graded    whether weight/total apply
 * @param weight    percent of the course grade, when graded
 * @param total     maximum mark, when graded
 * @param earned    mark earned, or {@code null} if not marked yet
 * @param completed whether the user has finished the event
 */
public record EventFields(String name,
                          String date,
                          String courseId,
                          boolean graded,
                          Double weight,
                          Double total,
                          Double earned,
                          boolean completed) {

    /**
     * Convenience factory for an ungraded event.
     *
     * @param name      event title
     * @param date      ISO date
     * @param courseId  course id or null for personal
     * @param completed completion flag
     * @return the fields
     */
    public static EventFields ungraded(String name, String date, String courseId, boolean completed) {
        return new EventFields(name, date, courseId, false, null, null, null, completed);
    }
}
