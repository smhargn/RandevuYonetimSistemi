package business.appointment.exception;

public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }

    public UnauthorizedAccessException() {
        super("Bu işlem için yetkiniz yok");
    }

    public UnauthorizedAccessException(String resource, String action) {
        super(String.format("%s %s için yetkiniz yok", resource, action));
    }
}
