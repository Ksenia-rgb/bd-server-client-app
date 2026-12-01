package bd.client.app.exceptions;

public class ValidationException extends  AppException {
    // User input error

    public ValidationException(String message) {
        super(message);
    }
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
