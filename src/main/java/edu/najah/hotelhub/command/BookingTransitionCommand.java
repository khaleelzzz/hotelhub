package edu.najah.hotelhub.command;

import edu.najah.hotelhub.exception.UndoNotAllowedException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingSnapshot;
import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.service.BookingService;

/**
 * Template for commands that move a booking to another state. Before executing it takes a
 * snapshot (memento); undo restores it, but only if nothing else changed the booking since.
 */
public abstract class BookingTransitionCommand implements Command {

    protected final BookingService bookingService;
    protected final String bookingId;
    private BookingSnapshot before;
    private int versionAfterExecute;

    protected BookingTransitionCommand(BookingService bookingService, String bookingId) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
    }

    protected abstract void perform();

    protected abstract BookingEventType undoEvent();

    /** Extra business rules that may forbid undo. */
    protected void ensureUndoable(Booking booking) {
    }

    @Override
    public final void execute() {
        Booking booking = bookingService.find(bookingId);
        BookingSnapshot snapshot = booking.snapshot();
        perform();
        before = snapshot;
        versionAfterExecute = booking.version();
    }

    @Override
    public final void undo() {
        Booking booking = bookingService.find(bookingId);
        if (booking.version() != versionAfterExecute) {
            throw new UndoNotAllowedException("Cannot undo \"" + description() + "\": booking " + bookingId
                    + " has changed since (now " + booking.status() + "). Undo the later actions first.");
        }
        ensureUndoable(booking);
        bookingService.revert(booking, before, undoEvent());
    }
}
