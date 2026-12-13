package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingStatus;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.refund.RefundCalculator;

import java.time.LocalDate;

/** Paid. Can be checked in, cancelled (refund rules apply) or marked as no-show. */
public class ConfirmedState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public BookingState checkIn() {
        return new CheckedInState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }

    @Override
    public BookingState markNoShow() {
        return new NoShowState();
    }

    @Override
    public Money refundDue(Booking booking, LocalDate today, RefundCalculator calculator) {
        return calculator.refundFor(booking, today);
    }

    @Override
    public boolean countsTowardRevenue() {
        return true;
    }
}
