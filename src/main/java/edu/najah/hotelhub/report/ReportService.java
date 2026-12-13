package edu.najah.hotelhub.report;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.repository.BookingRepository;
import edu.najah.hotelhub.repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

/**
 * Occupancy = booked room-nights in the month / (rooms x days in month), counting CONFIRMED,
 * CHECKED_IN and CHECKED_OUT bookings. Revenue = totals of those bookings checking in this month,
 * minus refunds paid on bookings checking in this month.
 */
public class ReportService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public ReportService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    public MonthlyReport monthly(YearMonth month) {
        List<Booking> all = bookings.findAll();
        List<Booking> counted = all.stream().filter(Booking::countsTowardRevenue).toList();

        int roomNights = counted.stream().mapToInt(b -> b.stay().nightsWithin(month)).sum();
        int roomCount = rooms.findAll().size();
        int days = month.lengthOfMonth();
        BigDecimal capacity = BigDecimal.valueOf((long) roomCount * days);
        BigDecimal occupancy = capacity.signum() == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(roomNights).divide(capacity, 4, RoundingMode.HALF_UP);

        List<Booking> checkingIn = counted.stream().filter(b -> YearMonth.from(b.stay().checkIn()).equals(month)).toList();
        Money gross = checkingIn.stream().map(Booking::total).reduce(Money.ZERO, Money::plus);
        Money refunds = all.stream()
                .filter(b -> YearMonth.from(b.stay().checkIn()).equals(month))
                .map(Booking::refundedAmount)
                .reduce(Money.ZERO, Money::plus);
        return new MonthlyReport(month, roomCount, days, roomNights, occupancy, gross, refunds,
                gross.minus(refunds), checkingIn.size());
    }
}
