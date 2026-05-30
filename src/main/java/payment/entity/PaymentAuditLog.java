package payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.enums.AuditAction;
import payment.enums.PaymentStatus;
import payment.enums.ProviderType;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_audit_logs", indexes = {
        @Index(name = "idx_payment_id", columnList = "paymentId"),
        @Index(name = "idx_changed_at", columnList = "changedAt")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String paymentId;

    @Column(nullable = false)
    private String merchantId;

    private String customerId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus newStatus;

    @Enumerated(EnumType.STRING)
    private ProviderType provider;

    @Enumerated(EnumType.STRING)
    private AuditAction action;

    private String providerTransactionId;

    private String remarks;

    @Column(columnDefinition = "TEXT")
    private String providerResponse;

    private int retryAttempt;

    private Long responseTimeMs;

    private String clientIp;

    private String traceId;

    @Column(nullable = false)
    private LocalDateTime changedAt;

}
