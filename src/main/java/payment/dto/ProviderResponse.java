package payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import payment.enums.ProviderType;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderResponse {

    private String providerTransactionId;
    private boolean success;
    private String message;
    private String errorCode;
    private ProviderType providerType;
    private Long responseTimeMs;
    private Map<String, String> metadata;
}
