package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.exception.UnknownProviderException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Holds the available policies and the active one; the manager switches it at runtime. */
public class PricingPolicySelector {

    private final Map<String, PricingPolicy> policies;
    private PricingPolicy active;

    public PricingPolicySelector(Map<String, PricingPolicy> policies, String initialKey) {
        this.policies = Collections.unmodifiableMap(new LinkedHashMap<>(policies));
        this.active = lookup(initialKey);
    }

    public PricingPolicy active() {
        return active;
    }

    public void activate(String key) {
        active = lookup(key);
    }

    public Set<String> keys() {
        return policies.keySet();
    }

    private PricingPolicy lookup(String key) {
        PricingPolicy policy = policies.get(key);
        if (policy == null) {
            throw new UnknownProviderException("pricing policy", key);
        }
        return policy;
    }
}
