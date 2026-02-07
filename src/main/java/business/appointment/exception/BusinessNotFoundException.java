package business.appointment.exception;

public class BusinessNotFoundException extends RuntimeException {

    public BusinessNotFoundException(String message) {
        super(message);
    }

    public BusinessNotFoundException() {
        super("İşletme bulunamadı");
    }

    public BusinessNotFoundException(String businessCode, boolean useCode) {
        super(String.format("'%s' işletme koduna sahip bir işletme bulunamadı", businessCode));
    }
}
