package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.BookingExtra;
import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.DoubleRoom;
import edu.najah.hotelhub.model.Email;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.model.SingleRoom;
import edu.najah.hotelhub.model.SuiteRoom;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingPolicySelector selector = new PricingPolicySelector(Map.of(
            "standard", new StandardPricingPolicy(List.of(new SummerSeasonAdjustment(), new LongStayAdjustment(),
                    new MembershipDiscountAdjustment())),
            "ramadan", new RamadanOfferPolicy()), "standard");
    private final PricingService pricing = new PricingService(selector);

    private static Guest guest(MembershipLevel level) {
        return new Guest("G-1", "Guest", Email.of("g@test.com"), null, level);
    }

    private static DateRange stay(int month, int day, int nights) {
        LocalDate in = LocalDate.of(2027, month, day);
        return DateRange.of(in, in.plusDays(nights));
    }

    @Test
    void p1RegularSingle() {
        assertEquals("174.00", pricing.quote(new SingleRoom("101", RoomStatus.AVAILABLE),
                guest(MembershipLevel.REGULAR), stay(3, 10, 3), List.of()).total().toString());
    }

    @Test
    void p2SilverDoubleWithExtraBed() {
        assertEquals("231.42", pricing.quote(new DoubleRoom("201", RoomStatus.AVAILABLE),
                guest(MembershipLevel.SILVER), stay(11, 5, 2), List.of(BookingExtra.EXTRA_BED)).total().toString());
    }

    @Test
    void p3GoldSuiteSummerLongStayWithExtras() {
        var quote = pricing.quote(new SuiteRoom("301", RoomStatus.AVAILABLE), guest(MembershipLevel.GOLD),
                stay(7, 1, 8), List.of(BookingExtra.AIRPORT_PICKUP, BookingExtra.LATE_CHECKOUT));
        assertEquals("1510.00", quote.subtotal().toString());
        assertEquals("1702.56", quote.total().toString());
    }

    @Test
    void decoratorsCanBeCombinedInAnyOrder() {
        var room = new SuiteRoom("301", RoomStatus.AVAILABLE);
        var a = pricing.quote(room, guest(MembershipLevel.REGULAR), stay(3, 1, 2),
                List.of(BookingExtra.LATE_CHECKOUT, BookingExtra.EXTRA_BED, BookingExtra.AIRPORT_PICKUP));
        var b = pricing.quote(room, guest(MembershipLevel.REGULAR), stay(3, 1, 2),
                List.of(BookingExtra.AIRPORT_PICKUP, BookingExtra.LATE_CHECKOUT, BookingExtra.EXTRA_BED));
        assertEquals(a.total(), b.total());
    }

    @Test
    void p4RamadanReplacesAllAdjustments() {
        selector.activate("ramadan");
        assertEquals("266.22", pricing.quote(new DoubleRoom("201", RoomStatus.AVAILABLE),
                guest(MembershipLevel.REGULAR), stay(2, 15, 3), List.of()).total().toString());
        assertEquals("Ramadan Offer", selector.active().name());
    }

    @Test
    void y2SuiteTwentyNights() {
        assertEquals("3784.50", pricing.quote(new SuiteRoom("301", RoomStatus.AVAILABLE),
                guest(MembershipLevel.REGULAR), stay(11, 1, 20), List.of()).total().toString());
    }
}
