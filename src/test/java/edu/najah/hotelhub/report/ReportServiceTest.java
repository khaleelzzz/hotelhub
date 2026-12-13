package edu.najah.hotelhub.report;

import edu.najah.hotelhub.TestHotel;
import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.MembershipLevel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static edu.najah.hotelhub.TestHotel.d;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportServiceTest {

    @Test
    void occupancyAndRevenue() {
        HotelHub hub = TestHotel.create("payfast", d(2, 1));
        var guest = TestHotel.guest(hub, MembershipLevel.REGULAR);
        Booking paid = hub.bookings().create(TestHotel.request(hub, guest, "101", d(3, 10), d(3, 13)));
        hub.bookings().pay(paid.id());
        hub.bookings().create(TestHotel.request(hub, guest, "102", d(3, 10), d(3, 13)));   // PENDING: not counted

        MonthlyReport report = hub.reports().monthly(YearMonth.of(2027, 3));
        assertEquals(3, report.bookedRoomNights());
        assertEquals(0, new BigDecimal("0.0121").compareTo(report.occupancyRate()));   // 3 / (8 x 31)
        assertEquals("174.00", report.revenue().toString());
    }
}
