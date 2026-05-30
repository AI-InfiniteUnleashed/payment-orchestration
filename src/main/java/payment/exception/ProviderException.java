package payment.exception;

import payment.enums.ProviderType;

public class ProviderException extends RuntimeException {

    private final ProviderType providerType;

    public ProviderException(ProviderType providerType, String message) {
        super(message);
        this.providerType = providerType;
    }

    public ProviderType getProviderType() {
        return providerType;
    }
}
