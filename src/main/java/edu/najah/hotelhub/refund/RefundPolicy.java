package edu.najah.hotelhub.refund;

import java.math.BigDecimal;

/** «Strategy»: refund percentage (0..1) given the days left until check-in. */
public interface RefundPolicy {

    String name();

    BigDecimal refundRate(long daysBeforeCheckIn);
}
