package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.BookingStatus;

/** Final state. Frees the room. */
public class CancelledState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public boolean blocksRoom() {
        return false;
    }
}
