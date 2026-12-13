package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.BookingStatus;

/** Created, not yet paid. Cancelling needs no refund. */
public class PendingState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    @Override
    public BookingState pay() {
        return new ConfirmedState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }
}
