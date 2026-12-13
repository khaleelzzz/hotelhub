package edu.najah.hotelhub.refund;

import java.math.BigDecimal;

/** 7+ days: 100%; 2-6 days: 50%; under 2 days: 0%. */
public class TieredRefundPolicy implements RefundPolicy {

    private static final long FULL_REFUND_DAYS = 7;
    private static final long HALF_REFUND_DAYS = 2;
    private static final BigDecimal HALF = new BigDecimal("0.50");

    @Override
    public String name() {
        return "Tiered (100% / 50% / 0%)";
    }

    @Override
    public BigDecimal refundRate(long daysBeforeCheckIn) {
        if (daysBeforeCheckIn >= FULL_REFUND_DAYS) {
            return BigDecimal.ONE;
        }
        return daysBeforeCheckIn >= HALF_REFUND_DAYS ? HALF : BigDecimal.ZERO;
    }
}
