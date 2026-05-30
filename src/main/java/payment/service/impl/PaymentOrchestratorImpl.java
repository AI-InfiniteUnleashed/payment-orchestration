package payment.service.impl;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import payment.dto.PaymentRequestDTO;
import payment.dto.PaymentResponseDTO;
import payment.dto.ProviderResponse;
import payment.entity.Payment;
import payment.entity.PaymentAuditLog;
import payment.enums.AuditAction;
import payment.enums.PaymentStatus;
import payment.enums.ProviderType;
import payment.exception.PaymentNotFoundException;
import payment.exception.PaymentProcessingException;
import payment.exception.ProviderException;
import payment.idempotency.IdempotencyStore;
import payment.provider.PaymentProvider;
import payment.repository.PaymentAuditLogRepository;
import payment.repository.PaymentRepository;
import payment.routing.RoutingStrategy;
import payment.service.PaymentOrchestrator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentOrchestratorImpl implements PaymentOrchestrator {

    private final PaymentRepository paymentRepository;
    private final PaymentAuditLogRepository auditLogRepository;
    private final RoutingStrategy routingStrategy;
    private final IdempotencyStore idempotencyStore;
    private final List<PaymentProvider> paymentProviders;
    private Map<ProviderType, PaymentProvider> providerMap;

    @PostConstruct
    public void init() {
        providerMap = paymentProviders.stream().collect(Collectors.toMap(PaymentProvider::getProviderType, Function.identity()));
    }

    @Override
    @Transactional
    public PaymentResponseDTO createPayment(
            PaymentRequestDTO request, String idempotencyKey) {

        Optional<PaymentResponseDTO> existing = idempotencyStore.get(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate request detected: {}", idempotencyKey);
            return existing.get();
        }

        Payment payment = Payment.builder().idempotencyKey(idempotencyKey).amount(request.getAmount()).currency(request.getCurrency()).paymentMethod(request.getPaymentMethod()).merchantId(request.getMerchantId()).customerId(request.getCustomerId())
                .paymentStatus(PaymentStatus.INITIATED)
                .retryCount(0)
                .build();

        payment = paymentRepository.save(payment);
        saveAuditLog(payment, null, PaymentStatus.INITIATED, AuditAction.PAYMENT_INITIATED, "Payment initiated", 0);

        ProviderType providerType = routingStrategy.determineProvider(payment);
        payment.setProviderType(providerType);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);
        saveAuditLog(payment, PaymentStatus.INITIATED,
                PaymentStatus.PROCESSING, AuditAction.PAYMENT_PROCESSING,
                "Routing to provider: " + providerType, 0);

        // Step 4: Provider call karo with retry/failover
        PaymentResponseDTO response = processWithRetryAndFailover(
                payment, providerType);

        // Step 5: Idempotency store karo
        idempotencyStore.store(idempotencyKey, response);

        return response;
    }

    private PaymentResponseDTO processWithRetryAndFailover(
            Payment payment, ProviderType providerType) {

        int maxRetries = 3;
        ProviderResponse providerResponse = null;

        // Retry
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("Attempt {} for payment {} on provider {}", attempt, payment.getId(), providerType);
                PaymentProvider provider = getProvider(providerType);
                long startTime = System.currentTimeMillis();
                providerResponse = provider.processPayment(payment);
                long responseTime = System.currentTimeMillis() - startTime;
                saveAuditLog(payment, PaymentStatus.PROCESSING, PaymentStatus.SENT_TO_PROVIDER, AuditAction.SENT_TO_PROVIDER, "Sent to provider attempt: " + attempt, attempt);

                if (providerResponse.isSuccess()) {
                    // Success
                    payment.setPaymentStatus(PaymentStatus.SUCCESS);
                    payment.setProviderTransactionId(providerResponse.getProviderTransactionId());
                    payment.setRetryCount(attempt - 1);
                    paymentRepository.save(payment);
                    saveAuditLog(payment, PaymentStatus.PROCESSING, PaymentStatus.SUCCESS, AuditAction.PAYMENT_SUCCESS, "Payment successful", attempt);
                    return mapToResponse(payment);
                }

                // Failed — retry
                payment.setRetryCount(attempt);
                paymentRepository.save(payment);
                saveAuditLog(payment, PaymentStatus.PROCESSING, PaymentStatus.FAILED, AuditAction.RETRY_ATTEMPTED, "Retry attempt: " + attempt, attempt);

            } catch (Exception e) {
                log.error("Provider {} error on attempt {}: {}",
                        providerType, attempt, e.getMessage());
            }
        }

        // Failover
        log.warn("All retries failed, triggering failover");
        ProviderType failoverProvider =
                routingStrategy.getFailoverProvider(providerType);

        saveAuditLog(payment, PaymentStatus.PROCESSING,
                PaymentStatus.PROCESSING,
                AuditAction.FAILOVER_TRIGGERED,
                "Failover to: " + failoverProvider, maxRetries);

        PaymentProvider failover = getProvider(failoverProvider);
        providerResponse = failover.processPayment(payment);

        if (providerResponse.isSuccess()) {
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setProviderType(failoverProvider);
            payment.setProviderTransactionId(providerResponse.getProviderTransactionId());
            paymentRepository.save(payment);

            saveAuditLog(payment, PaymentStatus.PROCESSING,
                    PaymentStatus.SUCCESS,
                    AuditAction.PAYMENT_SUCCESS,
                    "Failover successful", maxRetries);
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("All providers failed");
            paymentRepository.save(payment);

            saveAuditLog(payment, PaymentStatus.PROCESSING,
                    PaymentStatus.FAILED,
                    AuditAction.PAYMENT_FAILED,
                    "All providers failed", maxRetries);

            idempotencyStore.delete(payment.getIdempotencyKey());
        }

        return mapToResponse(payment);
    }

    private PaymentProvider getProvider(ProviderType type) {
        PaymentProvider provider = providerMap.get(type);
        if (provider == null) {
            throw new ProviderException(type, "No provider found for: " + type);
        }
        return provider;
    }

    @Override
    public PaymentResponseDTO getPayment(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));
        return mapToResponse(payment);
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByMerchant(
            String merchantId) {
        return paymentRepository.findByMerchantId(merchantId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponseDTO cancelPayment(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));

        if (payment.getPaymentStatus() != PaymentStatus.PENDING && payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new PaymentProcessingException(paymentId, "Cannot cancel payment in status: " + payment.getPaymentStatus());
        }

        PaymentStatus previous = payment.getPaymentStatus();
        payment.setPaymentStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(payment);
        saveAuditLog(payment, previous, PaymentStatus.CANCELLED, AuditAction.PAYMENT_CANCELLED, "Payment cancelled by merchant", 0);
        return mapToResponse(payment);
    }

    @Override
    public List<PaymentAuditLog> getPaymentHistory(String paymentId) {
        return auditLogRepository.findByPaymentIdOrderByChangedAtAsc(paymentId);
    }


    private void saveAuditLog(Payment payment,
                              PaymentStatus previous, PaymentStatus next,
                              AuditAction action, String remarks, int retryAttempt) {
        PaymentAuditLog log = PaymentAuditLog.builder().paymentId(payment.getId()).merchantId(payment.getMerchantId()).customerId(payment.getCustomerId()).previousStatus(previous).newStatus(next).provider(payment.getProviderType()).action(action).remarks(remarks).retryAttempt(retryAttempt).changedAt(LocalDateTime.now()).build();
        auditLogRepository.save(log);
    }

    private PaymentResponseDTO mapToResponse(Payment payment) {
        return PaymentResponseDTO.builder().paymentId(payment.getId()).idempotencyKey(payment.getIdempotencyKey()).amount(payment.getAmount()).currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getPaymentStatus())
                .provider(payment.getProviderType())
                .merchantId(payment.getMerchantId())
                .customerId(payment.getCustomerId())
                .providerTransactionId(payment.getProviderTransactionId())
                .failureReason(payment.getFailureReason())
                .retryCount(payment.getRetryCount())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
