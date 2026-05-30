package payment.idempotency.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import payment.dto.PaymentResponseDTO;
import payment.idempotency.IdempotencyStore;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class RedisIdempotencyStore implements IdempotencyStore {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String PREFIX = "idempotency:";
    private static final long TTL_HOURS = 24;

    @Override
    public Optional<PaymentResponseDTO> get(String key) {
        try {
            String value = redisTemplate.opsForValue().get(PREFIX + key);
            if (value != null) {
                log.info("Idempotency cache hit for key: {}", key);
                return Optional.of(objectMapper.readValue(value, PaymentResponseDTO.class));
            }
        } catch (Exception e) {
            log.error("Redis read error for key {}: {}", key, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void store(String key, PaymentResponseDTO response) {
        try {
            String value = objectMapper.writeValueAsString(response);
            redisTemplate.opsForValue().set(PREFIX + key, value, TTL_HOURS, TimeUnit.HOURS);
            log.info("Stored idempotency key: {}", key);
        } catch (Exception e) {
            log.error("Redis write error for key {}: {}", key, e.getMessage());
        }
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(PREFIX + key);
        log.info("Deleted idempotency key: {}", key);
    }

    @Override
    public boolean exists(String key) {
        return Boolean.TRUE.equals(
                redisTemplate.hasKey(PREFIX + key));
    }
}
