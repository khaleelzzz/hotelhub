package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** «ConcreteStrategy»: replaces all Standard adjustments with a single x0.85. */
public class RamadanOfferPolicy implements PricingPolicy {

    private static final BigDecimal FACTOR = new BigDecimal("0.85");

    @Override
    public String name() {
        return "Ramadan Offer";
    }

    @Override
    public BigDecimal apply(BigDecimal subtotal, PricingContext context) {
        return subtotal.multiply(FACTOR);
    }
}
