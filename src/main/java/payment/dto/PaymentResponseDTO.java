package payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.enums.PaymentMethod;
import payment.enums.PaymentStatus;
import payment.enums.ProviderType;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {

    private String paymentId;
    private String idempotencyKey;
    private Double amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private ProviderType provider;
    private String merchantId;
    private String customerId;
    private String providerTransactionId;
    private String failureReason;
    private int retryCount;
    private boolean isDuplicate;
    private Map<String, String> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
