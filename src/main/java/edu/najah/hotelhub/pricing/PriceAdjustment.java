package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** One multiplicative adjustment of the Standard policy. Returns 1 when it does not apply. */
public interface PriceAdjustment {

    BigDecimal factor(PricingContext context);
}
