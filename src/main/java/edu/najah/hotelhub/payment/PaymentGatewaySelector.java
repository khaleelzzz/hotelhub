package edu.najah.hotelhub.payment;

import edu.najah.hotelhub.exception.UnknownProviderException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Knows every configured gateway and which one is active (chosen by configuration / manager). */
public class PaymentGatewaySelector {

    private final Map<String, PaymentGateway> gatewaysByKey;
    private PaymentGateway active;

    public PaymentGatewaySelector(Map<String, PaymentGateway> gatewaysByKey, String initialKey) {
        this.gatewaysByKey = Collections.unmodifiableMap(new LinkedHashMap<>(gatewaysByKey));
        this.active = byKey(initialKey);
    }

    public PaymentGateway active() {
        return active;
    }

    public void activate(String key) {
        active = byKey(key);
    }

    public Set<String> keys() {
        return gatewaysByKey.keySet();
    }

    /** Refunds go back through the provider that took the payment, even after a switch. */
    public PaymentGateway byProviderName(String providerName) {
        return gatewaysByKey.values().stream()
                .filter(g -> g.providerName().equals(providerName))
                .findFirst()
                .orElseThrow(() -> new UnknownProviderException("payment provider", providerName));
    }

    private PaymentGateway byKey(String key) {
        PaymentGateway gateway = gatewaysByKey.get(key);
        if (gateway == null) {
            throw new UnknownProviderException("payment provider", key);
        }
        return gateway;
    }
}
