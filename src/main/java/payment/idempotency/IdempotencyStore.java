package payment.idempotency;

import payment.dto.PaymentResponseDTO;

import java.util.Optional;

public interface IdempotencyStore {

    Optional<PaymentResponseDTO> get(String key);

    void store(String key, PaymentResponseDTO response);

    void delete(String key);

    boolean exists(String key);
}