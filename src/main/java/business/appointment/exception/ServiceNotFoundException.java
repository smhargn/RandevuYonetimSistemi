package business.appointment.exception;

public class ServiceNotFoundException extends RuntimeException {

    public ServiceNotFoundException(String message) {
        super(message);
    }

    public ServiceNotFoundException() {
        super("Hizmet bulunamadı");
    }

    public ServiceNotFoundException(Long serviceId) {
        super(String.format("'%d' ID'li hizmet bulunamadı", serviceId));
    }
}
