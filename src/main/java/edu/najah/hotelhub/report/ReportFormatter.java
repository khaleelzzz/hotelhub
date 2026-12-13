package edu.najah.hotelhub.report;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReportFormatter {

    public String format(MonthlyReport r) {
        BigDecimal percent = r.occupancyRate().multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
        return String.join(System.lineSeparator(),
                "HOTELHUB MONTHLY REPORT - " + r.month(),
                "----------------------------------------",
                "Rooms                 : " + r.roomCount(),
                "Days in month         : " + r.daysInMonth(),
                "Booked room-nights    : " + r.bookedRoomNights(),
                "Occupancy rate        : " + percent + " %  (" + r.bookedRoomNights() + " / ("
                        + r.roomCount() + " x " + r.daysInMonth() + "))",
                "Bookings counted      : " + r.countedBookings() + "  (CONFIRMED, CHECKED_IN, CHECKED_OUT)",
                "Booking totals        : " + r.grossRevenue(),
                "Refunds paid          : " + r.refunds(),
                "Revenue               : " + r.revenue(),
                "");
    }
}
