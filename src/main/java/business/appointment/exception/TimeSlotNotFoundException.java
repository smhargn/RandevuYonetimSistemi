package business.appointment.exception;

public class TimeSlotNotFoundException extends RuntimeException {

    public TimeSlotNotFoundException(String message) {
        super(message);
    }

    public TimeSlotNotFoundException() {
        super("Zaman dilimi bulunamadı");
    }

    public TimeSlotNotFoundException(Long slotId) {
        super(String.format("'%d' ID'li zaman dilimi bulunamadı", slotId));
    }
}
