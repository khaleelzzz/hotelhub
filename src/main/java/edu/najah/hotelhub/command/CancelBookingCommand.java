package edu.najah.hotelhub.command;

import edu.najah.hotelhub.exception.UndoNotAllowedException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.service.BookingService;

/** Undo is refused once a refund has been paid out, because that money cannot be taken back. */
public class CancelBookingCommand extends BookingTransitionCommand {

    private Money refund = Money.ZERO;

    public CancelBookingCommand(BookingService bookingService, String bookingId) {
        super(bookingService, bookingId);
    }

    @Override
    protected void perform() {
        refund = bookingService.cancel(bookingId);
    }

    @Override
    protected void ensureUndoable(Booking booking) {
        booking.refund().ifPresent(paid -> {
            throw new UndoNotAllowedException("Cannot undo the cancellation of " + bookingId
                    + ": a refund of " + paid.amount() + " has already been paid back to the guest through "
                    + paid.provider() + " (ref " + paid.refundId() + "). Refunded money cannot be reclaimed "
                    + "automatically, so the booking stays CANCELLED; create a new booking instead.");
        });
        bookingService.ensureRoomFreeFor(booking);
    }

    @Override
    protected BookingEventType undoEvent() {
        return BookingEventType.CANCELLATION_UNDONE;
    }

    @Override
    public String description() {
        return "Cancel " + bookingId;
    }

    public Money refund() {
        return refund;
    }
}
