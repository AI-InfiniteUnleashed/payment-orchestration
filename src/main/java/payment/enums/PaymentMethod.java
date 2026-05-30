package payment.enums;

public enum PaymentMethod {

    // Card Based
    CARD,
    DEBIT_CARD,
    CREDIT_CARD,
    PREPAID_CARD,

    // UPI Based
    UPI,
    UPI_QR,
    UPI_INTENT,

    // Other Methods
    NET_BANKING,
    WALLET,
    BNPL // Buy Now Pay Later
}
