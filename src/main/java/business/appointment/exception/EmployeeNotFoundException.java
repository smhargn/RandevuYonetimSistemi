package business.appointment.exception;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }

    public EmployeeNotFoundException() {
        super("Çalışan bulunamadı");
    }

    public EmployeeNotFoundException(Long employeeId) {
        super(String.format("'%d' ID'li çalışan bulunamadı", employeeId));
    }
}
