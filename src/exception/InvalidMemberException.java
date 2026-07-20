package exception;

/**
 * Thrown when member data fails validation (e.g. invalid email format,
 * invalid phone number, duplicate member ID) or when login credentials
 * are incorrect.
 */
public class InvalidMemberException extends Exception {

    public InvalidMemberException(String message) {
        super(message);
    }
}
