package entities;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * A calendar event: a class, assignment, test or personal commitment.
 *
 * <p>An event is <em>academic</em> when it belongs to a course and <em>personal</em>
 * otherwise. Academic events may optionally be <em>graded</em>, in which case they carry a
 * {@link GradeInfo}. Personal events can never be graded.</p>
 */
public class Event {
    /** Pseudo course id used to represent "no course" (a personal event). */
    public static final String PERSONAL_COURSE_ID = "ID-Personal";

    private final String id;
    private String name;
    private String date;
    private boolean completed;
    private String courseID;
    private GradeInfo grade;

    /**
     * Creates an event.
     *
     * @param id        unique identifier
     * @param name      display name, must not be blank
     * @param date      ISO-8601 date ({@code YYYY-MM-DD})
     * @param completed whether the user has finished it
     * @param courseID  owning course id, or {@code null}/{@link #PERSONAL_COURSE_ID} for personal
     * @param grade     grade information, or {@code null} if ungraded
     * @throws IllegalArgumentException if the name is blank, the date is invalid,
     *                                  or a personal event is given a grade
     */
    public Event(String id, String name, String date, boolean completed,
                 String courseID, GradeInfo grade) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }
        if (!isValidDate(date)) {
            throw new IllegalArgumentException("Date must be in YYYY-MM-DD format");
        }
        final boolean personal = courseID == null || courseID.isBlank()
                || PERSONAL_COURSE_ID.equals(courseID);
        if (personal && grade != null) {
            throw new IllegalArgumentException("Personal events can't be graded");
        }

        this.id = id;
        this.name = name.trim();
        this.date = date;
        this.courseID = personal ? null : courseID;
        this.grade = grade;
        this.completed = completed || (grade != null && grade.isMarked());
    }

    /**
     * Checks whether a string is a valid ISO date.
     *
     * @param date the candidate string
     * @return true if it parses as {@code YYYY-MM-DD}
     */
    public static boolean isValidDate(String date) {
        if (date == null) {
            return false;
        }
        try {
            LocalDate.parse(date);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getDate() {
        return this.date;
    }

    /**
     * Returns the date as a {@link LocalDate}.
     *
     * @return the parsed date
     */
    public LocalDate getLocalDate() {
        return LocalDate.parse(this.date);
    }

    public boolean isCompleted() {
        return this.completed;
    }

    /**
     * Returns the owning course id, or {@link #PERSONAL_COURSE_ID} for personal events.
     *
     * @return a non-null course id
     */
    public String getCourseID() {
        if (this.courseID == null || this.courseID.isBlank()) {
            return PERSONAL_COURSE_ID;
        }
        return this.courseID;
    }

    public boolean isPersonal() {
        return PERSONAL_COURSE_ID.equals(getCourseID());
    }

    public boolean isPendingMark() {
        return isGraded() && isCompleted() && !grade.isMarked();
    }

    public boolean isGraded() {
        return this.grade != null;
    }

    /**
     * Whether this is a graded event that has not been completed yet.
     *
     * @return true for an in-progress graded event
     */
    public boolean isIPRGraded() {
        return isGraded() && !isCompleted();
    }

    /**
     * Returns the grade information if present.
     *
     * @return the grade, or empty for ungraded events
     */
    public Optional<GradeInfo> getGrade() {
        return Optional.ofNullable(grade);
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }
        this.name = name.trim();
    }

    public void setDate(String date) {
        if (!isValidDate(date)) {
            throw new IllegalArgumentException("Date must be in YYYY-MM-DD format");
        }
        this.date = date;
    }

    public void setGradeWeight(double newWeight) {
        requireGraded();
        this.grade.setWeight(newWeight);
    }

    public void setGradeTotal(double newTotal) {
        requireGraded();
        this.grade.setTotal(newTotal);
    }

    /**
     * Records the mark earned; recording a mark also marks the event completed.
     *
     * @param newEarned the earned mark, or {@code null} to clear it
     */
    public void setGradeEarned(Double newEarned) {
        requireGraded();
        this.grade.setEarned(newEarned);
        if (newEarned != null) {
            this.completed = true;
        }
    }

    private void requireGraded() {
        if (this.grade == null) {
            throw new IllegalStateException("Event is not graded");
        }
    }

    /**
     * Sets the completion flag. A graded event that already has a mark cannot be un-completed.
     *
     * @param done the new completion state
     * @throws IllegalArgumentException if trying to un-complete a marked event
     */
    public void markCompleted(boolean done) {
        if (!done && grade != null && grade.isMarked()) {
            throw new IllegalArgumentException("Marked events cannot be uncompleted.");
        }
        this.completed = done;
    }

    @Override
    public String toString() {
        return name + " (" + date + ")";
    }
}
