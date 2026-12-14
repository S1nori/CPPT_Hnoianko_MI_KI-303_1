package ua.lpnu.kzp;

/**
 * Signals a domain storage, CSV parsing, reflection, or file I/O error.
 */
public class DataStorageException extends Exception {

    /**
     * Creates a storage exception with a descriptive message.
     *
     * @param message explanation of the failed operation
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Creates a storage exception with a descriptive message and root cause.
     *
     * @param message explanation of the failed operation
     * @param cause   underlying technical exception
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}