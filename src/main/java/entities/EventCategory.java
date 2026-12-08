package entities;

import java.util.ArrayList;
import java.util.List;

/**
 * The categories an {@link Event} can belong to. Categories are derived from the event's
 * own state (course, grade, completion) so they can never be out of sync with it.
 *
 * <p>Each constant knows how to test an event, which makes the enum a small family of
 * interchangeable predicates (the <b>Strategy</b> pattern): new categories can be added
 * here without touching any filtering code.</p>
 */
public enum EventCategory {
    /** Belongs to a course. */
    ACADEMIC("Academic") {
        @Override
        public boolean matches(Event event) {
            return !event.isPersonal();
        }
    },
    /** Does not belong to a course. */
    PERSONAL("Personal") {
        @Override
        public boolean matches(Event event) {
            return event.isPersonal();
        }
    },
    /** Graded work that has been marked. */
    MARKED("Marked") {
        @Override
        public boolean matches(Event event) {
            return event.getGrade().map(GradeInfo::isMarked).orElse(false);
        }
    },
    /** Graded work that has no mark yet, or ungraded work. */
    NOT_MARKED("Not marked") {
        @Override
        public boolean matches(Event event) {
            return !MARKED.matches(event);
        }
    },
    /** The user has ticked it off. */
    COMPLETED("Completed") {
        @Override
        public boolean matches(Event event) {
            return event.isCompleted();
        }
    },
    /** Still to do. */
    UPCOMING("To do") {
        @Override
        public boolean matches(Event event) {
            return !event.isCompleted();
        }
    };

    private final String label;

    EventCategory(String label) {
        this.label = label;
    }

    /**
     * Human-readable label for drop-downs.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Tests whether an event belongs to this category.
     *
     * @param event the event to test
     * @return true if it belongs
     */
    public abstract boolean matches(Event event);

    /**
     * Lists all categories an event belongs to, in declaration order.
     *
     * @param event the event
     * @return the matching categories
     */
    public static List<EventCategory> categoriesOf(Event event) {
        final List<EventCategory> result = new ArrayList<>();
        for (EventCategory category : values()) {
            if (category.matches(event)) {
                result.add(category);
            }
        }
        return result;
    }

    @Override
    public String toString() {
        return label;
    }
}
