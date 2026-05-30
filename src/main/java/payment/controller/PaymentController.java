package payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import payment.dto.ApiResponseDTO;
import payment.dto.PaymentRequestDTO;
import payment.dto.PaymentResponseDTO;
import payment.entity.PaymentAuditLog;
import payment.enums.PaymentStatus;
import payment.service.PaymentOrchestrator;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentOrchestrator paymentOrchestrator;

    @PostMapping
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> createPayment(@RequestHeader("X-Idempotency-Key") String idempotencyKey, @Valid @RequestBody PaymentRequestDTO request) {
        log.info("Payment request received for merchant: {}", request.getMerchantId());
        PaymentResponseDTO response = paymentOrchestrator.createPayment(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDTO.success(response, "Payment processed successfully"));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> getPayment(@PathVariable String paymentId) {
        log.info("Fetching payment: {}", paymentId);
        PaymentResponseDTO response = paymentOrchestrator.getPayment(paymentId);
        return ResponseEntity.ok(ApiResponseDTO.success(response, "Payment fetched"));
    }

    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponseDTO<List<PaymentResponseDTO>>> getPaymentsByMerchant(@PathVariable String merchantId) {
        log.info("Fetching payments for merchant: {}", merchantId);
        List<PaymentResponseDTO> payments = paymentOrchestrator.getPaymentsByMerchant(merchantId);
        return ResponseEntity.ok(ApiResponseDTO.success(payments, "Payments fetched"));
    }

    @PatchMapping("/{paymentId}/cancel")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> cancelPayment(@PathVariable String paymentId) {
        log.info("Cancelling payment: {}", paymentId);
        PaymentResponseDTO response = paymentOrchestrator.cancelPayment(paymentId);
        return ResponseEntity.ok(ApiResponseDTO.success(response, "Payment cancelled"));
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<ApiResponseDTO<PaymentStatus>> getPaymentStatus(@PathVariable String paymentId) {
        log.info("Fetching status for payment: {}", paymentId);
        PaymentResponseDTO response = paymentOrchestrator.getPayment(paymentId);
        return ResponseEntity.ok(ApiResponseDTO.success(response.getStatus(), "Payment status fetched"));
    }

    // Audit history bhi add karo
    @GetMapping("/{paymentId}/history")
    public ResponseEntity<ApiResponseDTO<List<PaymentAuditLog>>> getPaymentHistory(@PathVariable String paymentId) {
        log.info("Fetching history for payment: {}", paymentId);
        List<PaymentAuditLog> history = paymentOrchestrator.getPaymentHistory(paymentId);
        return ResponseEntity.ok(ApiResponseDTO.success(history, "Payment history fetched"));
    }
}
