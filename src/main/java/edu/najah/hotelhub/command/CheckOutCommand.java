package edu.najah.hotelhub.command;

import edu.najah.hotelhub.exception.UndoNotAllowedException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.service.BookingService;

/** Undo: booking back to CHECKED_IN, room back to OCCUPIED, housekeeping task removed. */
public class CheckOutCommand extends BookingTransitionCommand {

    public CheckOutCommand(BookingService bookingService, String bookingId) {
        super(bookingService, bookingId);
    }

    @Override
    protected void perform() {
        bookingService.checkOut(bookingId);
    }

    @Override
    protected void ensureUndoable(Booking booking) {
        if (booking.room().status() != RoomStatus.DIRTY) {
            throw new UndoNotAllowedException("Cannot undo the check-out of " + bookingId + ": room "
                    + booking.room().number() + " has already been cleaned (" + booking.room().status() + ").");
        }
    }

    @Override
    protected BookingEventType undoEvent() {
        return BookingEventType.CHECK_OUT_UNDONE;
    }

    @Override
    public String description() {
        return "Check out " + bookingId;
    }
}
