package payment.service;

import payment.dto.PaymentRequestDTO;
import payment.dto.PaymentResponseDTO;
import payment.entity.PaymentAuditLog;

import java.util.List;

public interface PaymentOrchestrator {

    PaymentResponseDTO createPayment(PaymentRequestDTO request, String idempotencyKey);

    PaymentResponseDTO getPayment(String paymentId);

    List<PaymentResponseDTO> getPaymentsByMerchant(String merchantId);

    PaymentResponseDTO cancelPayment(String paymentId);

    List<PaymentAuditLog> getPaymentHistory(String paymentId);
}
