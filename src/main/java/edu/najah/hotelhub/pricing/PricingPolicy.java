package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** «Strategy»: turns the subtotal into the pre-VAT amount. Must not round. */
public interface PricingPolicy {

    String name();

    BigDecimal apply(BigDecimal subtotal, PricingContext context);
}
