package exception;

/**
 * Thrown when a member tries to borrow a book that currently has
 * zero available copies.
 */
public class BookNotAvailableException extends Exception {

    public BookNotAvailableException(String message) {
        super(message);
    }
}
