package edu.najah.hotelhub.command;

import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.service.BookingService;

/** Undo: booking back to CONFIRMED, room back to AVAILABLE. */
public class CheckInCommand extends BookingTransitionCommand {

    public CheckInCommand(BookingService bookingService, String bookingId) {
        super(bookingService, bookingId);
    }

    @Override
    protected void perform() {
        bookingService.checkIn(bookingId);
    }

    @Override
    protected BookingEventType undoEvent() {
        return BookingEventType.CHECK_IN_UNDONE;
    }

    @Override
    public String description() {
        return "Check in " + bookingId;
    }
}
