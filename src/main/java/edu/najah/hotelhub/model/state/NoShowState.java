package edu.najah.hotelhub.model.state;

import edu.najah.hotelhub.model.BookingStatus;

/** Final state. The guest never arrived; no refund. Frees the room. */
public class NoShowState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }

    @Override
    public boolean blocksRoom() {
        return false;
    }
}
