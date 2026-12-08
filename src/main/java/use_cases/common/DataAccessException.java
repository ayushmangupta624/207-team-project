package use_cases.common;

/**
 * Thrown by data access implementations when storage fails. It is unchecked and carries
 * no SQL types so that interactors can report a friendly failure without depending on
 * the persistence technology (Dependency Inversion).
 */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a user-presentable message.
     *
     * @param message what went wrong
     */
    public DataAccessException(String message) {
        super(message);
    }

    /**
     * Creates an exception wrapping a lower-level cause.
     *
     * @param message what went wrong
     * @param cause   the underlying exception
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
