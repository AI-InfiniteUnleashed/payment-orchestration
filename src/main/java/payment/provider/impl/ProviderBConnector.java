package payment.provider.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import payment.dto.ProviderResponse;
import payment.entity.Payment;
import payment.enums.ProviderType;
import payment.provider.PaymentProvider;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
// Handles UPI
public class ProviderBConnector implements PaymentProvider {

    @Override
    public ProviderResponse processPayment(Payment payment) {
        log.info("Provider B processing payment: {}", payment.getId());
        boolean success = Math.random() > 0.3;
        return ProviderResponse.builder().providerTransactionId(UUID.randomUUID().toString()).success(success).message(success ? "UPI Payment successful" : "UPI Payment failed").providerType(ProviderType.PROVIDER_B).responseTimeMs(System.currentTimeMillis()).build();
    }

    @Override
    public ProviderResponse checkStatus(String providerTransactionId) {
        log.info("Provider B checking status: {}", providerTransactionId);
        return ProviderResponse.builder().providerTransactionId(providerTransactionId).success(true).providerType(ProviderType.PROVIDER_B).build();
    }

    @Override
    public ProviderResponse initiateRefund(String providerTransactionId, Double amount) {
        log.info("Provider B refund: {}", providerTransactionId);
        return ProviderResponse.builder().providerTransactionId(providerTransactionId).success(true).message("UPI Refund initiated").providerType(ProviderType.PROVIDER_B).build();
    }

    @Override
    public boolean isHealthy() {
        return true;
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.PROVIDER_B;
    }
}
