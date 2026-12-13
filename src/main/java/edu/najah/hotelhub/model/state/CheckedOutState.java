package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.BookingStatus;

/** Final state. */
public class CheckedOutState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public boolean countsTowardRevenue() {
        return true;
    }
}
