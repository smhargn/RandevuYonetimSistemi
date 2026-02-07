package business.appointment.exception;

public class InvalidBusinessCodeException extends RuntimeException {

    public InvalidBusinessCodeException(String message) {
        super(message);
    }

    public InvalidBusinessCodeException() {
        super("Invalid business code");
    }
}
