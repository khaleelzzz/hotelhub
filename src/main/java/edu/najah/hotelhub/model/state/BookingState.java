package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingStatus;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.refund.RefundCalculator;

import java.time.LocalDate;

/**
 * «State»: each lifecycle state decides which actions are allowed and returns the next state.
 * Disallowed actions throw {@link edu.najah.hotelhub.exception.InvalidStateTransitionException}.
 */
public interface BookingState {

    BookingStatus status();

    BookingState pay();

    BookingState checkIn();

    BookingState checkOut();

    BookingState cancel();

    BookingState markNoShow();

    /** Refund owed if the booking is cancelled from this state. */
    Money refundDue(Booking booking, LocalDate today, RefundCalculator calculator);

    /** Whether a booking in this state keeps its room busy for its dates. */
    boolean blocksRoom();

    /** Whether the booking's total counts toward revenue and occupancy. */
    boolean countsTowardRevenue();
}
