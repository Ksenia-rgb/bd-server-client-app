package bd.client.app.exceptions;

public class DataAccessException extends AppException {
    // DB problem

    public DataAccessException(String message) {
        super(message);
    }
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
