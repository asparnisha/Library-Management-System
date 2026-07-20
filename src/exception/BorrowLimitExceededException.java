package exception;

/**
 * Thrown when a member attempts to borrow more than the maximum
 * allowed number of books (3) at the same time.
 */
public class BorrowLimitExceededException extends Exception {

    public BorrowLimitExceededException(String message) {
        super(message);
    }
}
