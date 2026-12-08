package use_cases.sync_courses;

/**
 * Thrown when a {@link CourseProviderInterface} cannot supply courses (no network, bad
 * token, API error). Carries a message that is safe to show to the user.
 */
public class CourseProviderException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what went wrong
     */
    public CourseProviderException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a cause.
     *
     * @param message what went wrong
     * @param cause   the underlying exception
     */
    public CourseProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
