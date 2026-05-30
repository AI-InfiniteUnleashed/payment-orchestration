package payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import payment.entity.Payment;
import payment.enums.PaymentStatus;
import payment.enums.ProviderType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {

    // Idempotency check
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    // Merchant ke saare payments
    List<Payment> findByMerchantId(String merchantId);

    // Customer ke saare payments
    List<Payment> findByCustomerId(String customerId);

    // Status ke basis pe
    List<Payment> findByStatus(PaymentStatus status);

    // Merchant + Status filter
    List<Payment> findByMerchantIdAndStatus(
            String merchantId, PaymentStatus status);

    // Failed payments jo retry ke liye pending hain
    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' " + "AND p.retryCount < 3 " + "AND p.updatedAt < :cutoffTime")
    List<Payment> findRetryablePayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    // Provider wise payments
    List<Payment> findByProvider(ProviderType provider);

    // Duplicate check
    boolean existsByIdempotencyKey(String idempotencyKey);

    // Date range query
    @Query("SELECT p FROM Payment p WHERE " + "p.merchantId = :merchantId " + "AND p.createdAt BETWEEN :startDate AND :endDate")
    List<Payment> findByMerchantIdAndDateRange(@Param("merchantId") String merchantId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}