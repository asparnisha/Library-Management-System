package exception;

/**
 * Thrown when a requested Book cannot be found in the library records
 * (e.g. searching, updating, deleting, or borrowing a book with an
 * invalid or non-existent Book ID).
 */
public class BookNotFoundException extends Exception {

    public BookNotFoundException(String message) {
        super(message);
    }
}
