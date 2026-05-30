package payment.exception;

public class DuplicatePaymentException extends RuntimeException {

    public DuplicatePaymentException(String idempotencyKey) {
        super("Duplicate payment request with key: " + idempotencyKey);
    }
}
