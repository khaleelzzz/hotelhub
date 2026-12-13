package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.exception.InvalidStateTransitionException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.refund.RefundCalculator;

import java.time.LocalDate;

/** Default: every action is rejected. Concrete states override only what they allow. */
public abstract class AbstractBookingState implements BookingState {

    @Override
    public BookingState pay() {
        throw reject("pay");
    }

    @Override
    public BookingState checkIn() {
        throw reject("check in");
    }

    @Override
    public BookingState checkOut() {
        throw reject("check out");
    }

    @Override
    public BookingState cancel() {
        throw reject("cancel");
    }

    @Override
    public BookingState markNoShow() {
        throw reject("mark as no-show");
    }

    @Override
    public Money refundDue(Booking booking, LocalDate today, RefundCalculator calculator) {
        return Money.ZERO;
    }

    @Override
    public boolean blocksRoom() {
        return true;
    }

    @Override
    public boolean countsTowardRevenue() {
        return false;
    }

    protected InvalidStateTransitionException reject(String action) {
        return new InvalidStateTransitionException(action, status().name());
    }

    @Override
    public String toString() {
        return status().name();
    }
}
