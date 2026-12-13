package edu.najah.hotelhub.model;

import java.util.Objects;

/** Proof of a refund paid back to the guest through the original provider. */
public record RefundReceipt(String provider, String refundId, Money amount) {
    public RefundReceipt {
        Objects.requireNonNull(provider);
        Objects.requireNonNull(refundId);
        Objects.requireNonNull(amount);
    }
}
