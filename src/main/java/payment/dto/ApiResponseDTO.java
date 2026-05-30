package payment.dto;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDTO<T> {

    private boolean success;
    private String message;
    private String traceId;
    private LocalDateTime timestamp;
    private T data;

    public static <T> ApiResponseDTO<T> success(T data, String message) {
        return ApiResponseDTO.<T>builder().success(true).message(message).data(data).timestamp(LocalDateTime.now()).traceId(UUID.randomUUID().toString()).build();
    }

    public static <T> ApiResponseDTO<T> failure(String message) {
        return ApiResponseDTO.<T>builder().success(false).message(message).timestamp(LocalDateTime.now()).traceId(UUID.randomUUID().toString()).build();
    }
}
