package edu.najah.hotelhub.model;

import java.util.Objects;

/** Proof of a successful payment; remembers which provider took the money. */
public record PaymentReceipt(String provider, String transactionId, Money amount) {
    public PaymentReceipt {
        Objects.requireNonNull(provider);
        Objects.requireNonNull(transactionId);
        Objects.requireNonNull(amount);
    }
}
