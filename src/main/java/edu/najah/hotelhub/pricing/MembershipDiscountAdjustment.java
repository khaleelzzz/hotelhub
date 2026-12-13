package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** SILVER x0.95, GOLD x0.90 (factor stored on the MembershipLevel itself). */
public class MembershipDiscountAdjustment implements PriceAdjustment {

    @Override
    public BigDecimal factor(PricingContext context) {
        return context.guest().membership().priceFactor();
    }
}
