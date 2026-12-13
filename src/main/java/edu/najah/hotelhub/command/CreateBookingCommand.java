package edu.najah.hotelhub.command;

import edu.najah.hotelhub.exception.UndoNotAllowedException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.service.BookingService;

/** Creates a booking; undo withdraws it while it is still unpaid; redo puts the same booking back. */
public class CreateBookingCommand implements Command {

    private final BookingService bookingService;
    private final Booking.Builder request;
    private Booking booking;
    private int versionAfterExecute;

    public CreateBookingCommand(BookingService bookingService, Booking.Builder request) {
        this.bookingService = bookingService;
        this.request = request;
    }

    @Override
    public void execute() {
        booking = bookingService.create(request);
        versionAfterExecute = booking.version();
    }

    @Override
    public void undo() {
        if (booking.payment().isPresent()) {
            throw new UndoNotAllowedException("Cannot undo the creation of booking " + booking.id()
                    + ": it has already been paid. Cancel it instead so the refund rules are applied.");
        }
        if (booking.version() != versionAfterExecute) {
            throw new UndoNotAllowedException("Cannot undo the creation of booking " + booking.id()
                    + ": it has changed since (now " + booking.status() + ").");
        }
        bookingService.withdraw(booking);
    }

    @Override
    public void redo() {
        bookingService.reinstate(booking);
        versionAfterExecute = booking.version();
    }

    @Override
    public String description() {
        return "Create booking" + (booking == null ? "" : " " + booking.id());
    }

    public Booking booking() {
        return booking;
    }
}
