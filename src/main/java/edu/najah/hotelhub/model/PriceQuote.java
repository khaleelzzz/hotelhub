package edu.najah.hotelhub.model;

import java.util.Objects;

/** Price fixed when the booking is created; later policy switches never change it. */
public record PriceQuote(Money subtotal, Money total, String policyName, String breakdown) {
    public PriceQuote {
        Objects.requireNonNull(subtotal);
        Objects.requireNonNull(total);
        Objects.requireNonNull(policyName);
        Objects.requireNonNull(breakdown);
    }
}
