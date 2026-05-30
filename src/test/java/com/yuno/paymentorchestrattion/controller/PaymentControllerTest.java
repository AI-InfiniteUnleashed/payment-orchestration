package com.yuno.paymentorchestrattion.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import payment.controller.PaymentController;
import payment.dto.PaymentRequestDTO;
import payment.dto.PaymentResponseDTO;
import payment.enums.PaymentMethod;
import payment.enums.PaymentStatus;
import payment.enums.ProviderType;
import payment.exception.GlobalExceptionHandler;
import payment.exception.PaymentNotFoundException;
import payment.service.PaymentOrchestrator;

import java.util.UUID;


@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc
@Import({PaymentController.class, GlobalExceptionHandler.class})
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentOrchestrator paymentOrchestrator;

    @Autowired
    private ObjectMapper objectMapper;

    // ==================
    // POSITIVE TEST CASES
    // ==================

    @Test
    @DisplayName("POST /payments - Valid CARD payment created successfully")
    void createPayment_ValidCardRequest_Returns201() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(100.00)
                .currency("INR")
                .paymentMethod(PaymentMethod.CARD)
                .merchantId("MERCHANT_001")
                .customerId("CUSTOMER_001")
                .build();

        PaymentResponseDTO response = PaymentResponseDTO.builder()
                .paymentId(UUID.randomUUID().toString())
                .status(PaymentStatus.SUCCESS)
                .amount(100.00)
                .currency("INR")
                .provider(ProviderType.PROVIDER_A)
                .build();

        when(paymentOrchestrator.createPayment(any(), any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/payments").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.provider").value("PROVIDER_A"));
    }

    @Test
    @DisplayName("POST /payments - Valid UPI payment created successfully")
    void createPayment_ValidUpiRequest_Returns201() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(500.00)
                .currency("INR")
                .paymentMethod(PaymentMethod.UPI)
                .merchantId("MERCHANT_001")
                .build();

        PaymentResponseDTO response = PaymentResponseDTO.builder()
                .paymentId(UUID.randomUUID().toString())
                .status(PaymentStatus.SUCCESS)
                .provider(ProviderType.PROVIDER_B)
                .build();

        when(paymentOrchestrator.createPayment(any(), any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/payments")
                        .header("X-Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.provider").value("PROVIDER_B"));
    }

    @Test
    @DisplayName("GET /payments/{id} - Fetch existing payment successfully")
    void getPayment_ExistingId_Returns200() throws Exception {
        String paymentId = UUID.randomUUID().toString();
        PaymentResponseDTO response = PaymentResponseDTO.builder()
                .paymentId(paymentId)
                .status(PaymentStatus.SUCCESS)
                .amount(100.00)
                .build();

        when(paymentOrchestrator.getPayment(paymentId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/payments/" + paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentId").value(paymentId))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"));
    }

    @Test
    @DisplayName("PATCH /payments/{id}/cancel - Cancel pending payment")
    void cancelPayment_PendingPayment_Returns200() throws Exception {
        String paymentId = UUID.randomUUID().toString();
        PaymentResponseDTO response = PaymentResponseDTO.builder()
                .paymentId(paymentId)
                .status(PaymentStatus.CANCELLED)
                .build();

        when(paymentOrchestrator.cancelPayment(paymentId))
                .thenReturn(response);

        mockMvc.perform(patch("/api/v1/payments/" + paymentId + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    // ==================
    // NEGATIVE TEST CASES
    // ==================

    @Test
    @DisplayName("POST /payments - Missing idempotency key header")
    void createPayment_MissingIdempotencyKey_Returns400() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(100.00)
                .currency("INR")
                .paymentMethod(PaymentMethod.CARD)
                .merchantId("MERCHANT_001")
                .build();

        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /payments - Negative amount")
    void createPayment_NegativeAmount_Returns400() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(-100.00)
                .currency("INR")
                .paymentMethod(PaymentMethod.CARD)
                .merchantId("MERCHANT_001")
                .build();
        mockMvc.perform(post("/api/v1/payments").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false)).andExpect(jsonPath("$.data.amount").value("Minimum amount is 0.01"));
    }

    @Test
    @DisplayName("POST /payments - Invalid currency format")
    void createPayment_InvalidCurrency_Returns400() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(100.00)
                .currency("inr") // lowercase — invalid
                .paymentMethod(PaymentMethod.CARD)
                .merchantId("MERCHANT_001")
                .build();
        mockMvc.perform(post("/api/v1/payments").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /payments - Missing payment method")
    void createPayment_MissingPaymentMethod_Returns400() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder()
                .amount(100.00)
                .currency("INR")
                .merchantId("MERCHANT_001")
                .build();
        mockMvc.perform(post("/api/v1/payments").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /payments/{id} - Payment not found")
    void getPayment_NonExistingId_Returns404() throws Exception {
        String paymentId = "non-existing-id";
        when(paymentOrchestrator.getPayment(paymentId)).thenThrow(new PaymentNotFoundException(paymentId));
        mockMvc.perform(get("/api/v1/payments/" + paymentId)).andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /payments - Amount exceeds maximum limit")
    void createPayment_ExceedsMaxAmount_Returns400() throws Exception {
        PaymentRequestDTO request = PaymentRequestDTO.builder().amount(9999999.00).currency("INR").paymentMethod(PaymentMethod.CARD).merchantId("MERCHANT_001").build();
        mockMvc.perform(post("/api/v1/payments").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

}
