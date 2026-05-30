package payment.enums;

public enum PaymentStatus {

    // Initial States
    INITIATED,
    PENDING,

    // Processing states
    PROCESSING,
    SENT_TO_PROVIDER,
    AWAITING_CONFIRMATION,

    // Success States
    SUCCESS,
    PARTIALLY_CAPTURED,

    // Failed States
    FAILED,
    DECLINED,
    TIMED_OUT,

    // Special States
    DUPLICATE,
    CANCELLED,
    REFUNDED,
    REFUND_PENDING,
    CHARGEBACK
}
