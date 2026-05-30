package payment.routing.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import payment.entity.Payment;
import payment.enums.PaymentMethod;
import payment.enums.ProviderType;
import payment.exception.PaymentProcessingException;
import payment.exception.ProviderException;
import payment.routing.RoutingStrategy;

@Component
@Slf4j
public class PaymentRoutingStrategy implements RoutingStrategy {

    @Override
    public ProviderType determineProvider(Payment payment) {
        log.info("Determining provider for payment method: {}", payment.getPaymentMethod());

        return switch (payment.getPaymentMethod()) {
            case CARD, CREDIT_CARD, DEBIT_CARD, PREPAID_CARD -> ProviderType.PROVIDER_A;
            case UPI, UPI_QR, UPI_INTENT -> ProviderType.PROVIDER_B;
            case NET_BANKING, WALLET -> ProviderType.PROVIDER_A;
            case BNPL -> ProviderType.PROVIDER_B;
            default -> throw new PaymentProcessingException(payment.getId(), "No provider found for: " + payment.getPaymentMethod());
        };
    }

    @Override
    public ProviderType getFailoverProvider(ProviderType failedProvider) {
        log.warn("Failover triggered from provider: {}", failedProvider);
        return switch (failedProvider) {
            case PROVIDER_A -> ProviderType.PROVIDER_B;
            case PROVIDER_B -> ProviderType.PROVIDER_A;
            default -> throw new ProviderException(failedProvider, "No failover available for: " + failedProvider);
        };
    }

    @Override
    public boolean supports(PaymentMethod paymentMethod) {
        return paymentMethod != null;
    }
}
