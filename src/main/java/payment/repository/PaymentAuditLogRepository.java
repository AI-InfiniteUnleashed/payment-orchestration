package payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import payment.entity.PaymentAuditLog;
import payment.enums.AuditAction;
import payment.enums.ProviderType;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentAuditLogRepository extends JpaRepository<PaymentAuditLog, String> {

    // Payment ki poori history
    List<PaymentAuditLog> findByPaymentIdOrderByChangedAtAsc(String paymentId);

    // Specific action ke logs
    List<PaymentAuditLog> findByPaymentIdAndAction(String paymentId, AuditAction action);

    // Retry attempts count
    @Query("SELECT COUNT(a) FROM PaymentAuditLog a " + "WHERE a.paymentId = :paymentId " + "AND a.action = 'RETRY_ATTEMPTED'")
    int countRetryAttempts(@Param("paymentId") String paymentId);

    // Provider wise failure logs
    @Query("SELECT a FROM PaymentAuditLog a " + "WHERE a.provider = :provider " + "AND a.newStatus = 'FAILED' " + "AND a.changedAt > :since")
    List<PaymentAuditLog> findProviderFailures(@Param("provider") ProviderType provider, @Param("since") LocalDateTime since);
}
