package bd.client.app.exceptions;

public class BusinessException extends AppException {
    // Violation of business logic

    public BusinessException(String message) {
        super(message);
    }
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
