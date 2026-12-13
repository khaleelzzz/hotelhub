package edu.najah.hotelhub.refund;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.Money;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;

/**
 * Chooses the refund strategy by membership level (configured in Main: GOLD -> full, others ->
 * tiered) and applies it to the amount paid, rounding to 2 dp HALF_UP.
 */
public class MembershipRefundCalculator implements RefundCalculator {

    private final Map<MembershipLevel, RefundPolicy> overrides;
    private final RefundPolicy defaultPolicy;

    public MembershipRefundCalculator(RefundPolicy defaultPolicy, Map<MembershipLevel, RefundPolicy> overrides) {
        this.defaultPolicy = defaultPolicy;
        this.overrides = overrides.isEmpty() ? new EnumMap<>(MembershipLevel.class) : new EnumMap<>(overrides);
    }

    public RefundPolicy policyFor(MembershipLevel level) {
        return overrides.getOrDefault(level, defaultPolicy);
    }

    @Override
    public Money refundFor(Booking booking, LocalDate today) {
        long daysBefore = ChronoUnit.DAYS.between(today, booking.stay().checkIn());
        RefundPolicy policy = policyFor(booking.guest().membership());
        return booking.total().times(policy.refundRate(daysBefore));
    }
}
