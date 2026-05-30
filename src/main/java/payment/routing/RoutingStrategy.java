package payment.routing;

import payment.entity.Payment;
import payment.enums.PaymentMethod;
import payment.enums.ProviderType;

public interface RoutingStrategy {

    // Konsa provider use karna hai
    ProviderType determineProvider(Payment payment);

    // Failover provider kaun hoga
    ProviderType getFailoverProvider(ProviderType failedProvider);

    // Is payment method ko handle kar sakta hai
    boolean supports(PaymentMethod paymentMethod);
}
