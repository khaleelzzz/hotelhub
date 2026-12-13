package edu.najah.hotelhub.refund;

import edu.najah.hotelhub.TestHotel;
import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.MembershipLevel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static edu.najah.hotelhub.TestHotel.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefundTest {

    @Test
    void tieredPolicyBoundaries() {
        TieredRefundPolicy policy = new TieredRefundPolicy();
        assertEquals(0, BigDecimal.ONE.compareTo(policy.refundRate(7)));
        assertEquals(0, new BigDecimal("0.5").compareTo(policy.refundRate(6)));
        assertEquals(0, new BigDecimal("0.5").compareTo(policy.refundRate(2)));
        assertEquals(0, BigDecimal.ZERO.compareTo(policy.refundRate(1)));
    }

    @Test
    void refundGoesBackThroughTheProviderThatTookThePayment() {
        HotelHub hub = TestHotel.create("globalpay", d(2, 1));
        Booking b = hub.bookings().create(TestHotel.request(hub,
                TestHotel.guest(hub, MembershipLevel.SILVER), "101", d(3, 10), d(3, 13)));
        hub.bookings().pay(b.id());
        hub.paymentGateways().activate("payfast");
        hub.clock().setDate(d(3, 1));
        hub.bookings().cancel(b.id());
        assertEquals("GlobalPay", b.refund().orElseThrow().provider());
        assertTrue(b.refundedAmount().isPositive());
    }
}
