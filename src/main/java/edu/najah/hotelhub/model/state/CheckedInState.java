package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.BookingStatus;

public class CheckedInState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public BookingState checkOut() {
        return new CheckedOutState();
    }

    @Override
    public boolean countsTowardRevenue() {
        return true;
    }
}
