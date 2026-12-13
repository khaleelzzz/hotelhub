package edu.najah.hotelhub.pricing;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** Check-in in July or August: x1.20. */
public class SummerSeasonAdjustment implements PriceAdjustment {

    private static final Set<Month> SUMMER = EnumSet.of(Month.JULY, Month.AUGUST);
    private static final BigDecimal FACTOR = new BigDecimal("1.20");

    @Override
    public BigDecimal factor(PricingContext context) {
        return SUMMER.contains(context.stay().checkIn().getMonth()) ? FACTOR : BigDecimal.ONE;
    }
}
