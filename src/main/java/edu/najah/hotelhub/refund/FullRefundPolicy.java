package edu.najah.hotelhub.refund;

import java.math.BigDecimal;

/** Always 100% (GOLD members). */
public class FullRefundPolicy implements RefundPolicy {

    @Override
    public String name() {
        return "Full refund";
    }

    @Override
    public BigDecimal refundRate(long daysBeforeCheckIn) {
        return BigDecimal.ONE;
    }
}
