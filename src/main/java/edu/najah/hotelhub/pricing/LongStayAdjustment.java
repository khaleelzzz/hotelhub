package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** 7 or more nights: x0.90. */
public class LongStayAdjustment implements PriceAdjustment {

    private static final int MIN_NIGHTS = 7;
    private static final BigDecimal FACTOR = new BigDecimal("0.90");

    @Override
    public BigDecimal factor(PricingContext context) {
        return context.stay().nights() >= MIN_NIGHTS ? FACTOR : BigDecimal.ONE;
    }
}
