package exception;

/**
 * Thrown when a requested Member cannot be found in the library records.
 */
public class MemberNotFoundException extends Exception {

    public MemberNotFoundException(String message) {
        super(message);
    }
}
