package use_cases.common;

import java.util.Optional;

import entities.Event;
import entities.GradeInfo;

/**
 * Validates {@link EventFields} and builds {@link Event} entities from them.
 *
 * <p>Keeping the rules in one place means the add and edit use cases can never drift
 * apart (Single Responsibility: this class only knows how to judge user input).</p>
 */
public final class EventValidator {

    private EventValidator() {
    }

    /**
     * Checks the fields and returns the first problem found.
     *
     * @param fields       the user's input
     * @param courseExists whether the chosen course id is known (ignored for personal events)
     * @return an error message, or empty if the fields are valid
     */
    public static Optional<String> validate(EventFields fields, boolean courseExists) {
        if (fields.name() == null || fields.name().isBlank()) {
            return Optional.of("Event name is required.");
        }
        if (!Event.isValidDate(fields.date())) {
            return Optional.of("Enter a valid date (YYYY-MM-DD).");
        }
        final boolean personal = isPersonal(fields.courseId());
        if (!personal && !courseExists) {
            return Optional.of("Please select a course or Personal.");
        }
        if (fields.graded()) {
            if (personal) {
                return Optional.of("Personal events cannot be graded.");
            }
            final Double weight = fields.weight();
            final Double total = fields.total();
            final Double earned = fields.earned();
            if (weight == null || !Double.isFinite(weight) || weight < 0 || weight > GradeInfo.MAX_WEIGHT) {
                return Optional.of("Weight must be between 0 and 100.");
            }
            if (total == null || !Double.isFinite(total) || total <= 0) {
                return Optional.of("Total marks must be positive.");
            }
            if (earned != null && (!Double.isFinite(earned) || earned < 0)) {
                return Optional.of("Earned marks cannot be negative.");
            }
        }
        return Optional.empty();
    }

    /**
     * Builds an {@link Event} from already-validated fields.
     *
     * @param id     the id to give the event
     * @param fields validated fields
     * @return the new entity
     */
    public static Event build(String id, EventFields fields) {
        final String courseId = isPersonal(fields.courseId()) ? null : fields.courseId();
        GradeInfo grade = null;
        if (fields.graded()) {
            grade = new GradeInfo(fields.weight(), fields.total(), fields.earned());
        }
        return new Event(id, fields.name().trim(), fields.date(), fields.completed(), courseId, grade);
    }

    /**
     * Whether a course id denotes a personal (course-less) event.
     *
     * @param courseId the id to check
     * @return true if personal
     */
    public static boolean isPersonal(String courseId) {
        return courseId == null || courseId.isBlank() || Event.PERSONAL_COURSE_ID.equals(courseId);
    }
}
