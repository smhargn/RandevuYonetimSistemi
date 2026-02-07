package business.appointment.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException() {
        super("Kullanıcı bulunamadı");
    }

    public UserNotFoundException(String identifier, String fieldName) {
        super(String.format("'%s' %s ile bir kullanıcı bulunamadı", identifier, fieldName));
    }
}
