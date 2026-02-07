package business.appointment.exception;

public class BranchNotFoundException extends RuntimeException {

    public BranchNotFoundException(String message) {
        super(message);
    }

    public BranchNotFoundException() {
        super("Şube bulunamadı");
    }

    public BranchNotFoundException(Long branchId) {
        super(String.format("'%d' ID'li şube bulunamadı", branchId));
    }
}
