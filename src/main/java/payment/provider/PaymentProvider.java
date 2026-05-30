package payment.provider;

import payment.dto.ProviderResponse;
import payment.entity.Payment;
import payment.enums.ProviderType;

public interface PaymentProvider {

    // Payment process karo
    ProviderResponse processPayment(Payment payment);

    // Payment status check karo
    ProviderResponse checkStatus(String providerTransactionId);

    // Refund initiate karo
    ProviderResponse initiateRefund(String providerTransactionId, Double amount);

    // Provider healthy hai ya nahi
    boolean isHealthy();

    // Konsa provider hai
    ProviderType getProviderType();
}
