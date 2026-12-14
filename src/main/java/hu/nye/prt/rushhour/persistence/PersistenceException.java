package hu.nye.prt.rushhour.persistence;

/**
 * Thrown when the database cannot be read or written. It wraps the checked SQLException
 * so callers outside the persistence package do not depend on JDBC.
 */
public class PersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what failed
     * @param cause   the original database error
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
