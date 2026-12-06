package bd.client.app.exceptions;

public class AuthException extends AppException {
    // Problems with user authentication

    public AuthException(String message) {
        super(message);
    }
    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
